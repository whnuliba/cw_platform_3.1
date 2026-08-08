package com.chr.project.square.fms.service.impl;


import com.alibaba.fastjson.JSON;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.dto.OCVDto;
import com.chr.project.square.fms.entity.*;

import com.chr.project.square.fms.mapper.CellAttributeMapper;
import com.chr.project.square.fms.mapper.OCVMapper;
import com.chr.project.square.fms.pojo.OCV1Po;
import com.chr.project.square.fms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OCVServiceImpl implements OCVService {

    @Autowired
    private OCVMapper ocvMapper;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private CellAttributeMapper cellAttributeMapper;
    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;

    @Override
    public int save(OCV record) {
        return ocvMapper.insert(record);
    }

    @Override
    public int edit(OCV record) {
        return ocvMapper.updateByPrimaryKey(record);
    }

    @Override
    public int del(String tableName,Long Id) {
        return ocvMapper.deleteByPrimaryKey(tableName,Id);
    }

    @Override
    public Page<OCV> getPages(Page<OCVDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new OCVDto());
        List<OCV> lst =ocvMapper.getOCV(page);
        int count = ocvMapper.getOCVTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    public Page<OCV> getOCV(Page<OCVDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new OCVDto());
        List<OCV> lst =ocvMapper.getOCV(page);
        int count = ocvMapper.getOCVTotal(page);
        return Page.getPage(lst,count);
    }
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int insertBatch(String tableName,List<OCV> data) {
        List<String> cellBarCodes = data.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        List<String> filterCells =ocvMapper.selectCellsByCellBarCodes(tableName,cellBarCodes);
        if(filterCells!=null && filterCells.size()>0){
            data.forEach(c->{
                if(filterCells.contains(c.getCellBarCode()) && c.getRetest()==null)
                {
                    c.setRetest(Constant.ReTestState.RETEST.getValue());
                }
            });
            ocvMapper.updateStatusByCellBarCodes(tableName,MyConstant.DeviceDataState.OLD.getValue(),filterCells);
        }
        int h = ocvMapper.insertBatch(tableName,data);
        if(h<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        String processName = data.get(0).getProcessName();
        String cellType = data.get(0).getCellType();
        //获取OCV1的值
        List<OCV1Po> ocv1Pos = null;
        /***
         *若需要上位计算K值 则在此处理
         */
        //修改当前工艺
        //通过当前工序获取下一个工序
        String trayNo = data.get(0).getTrayCode();
        Result<ProcessFlowView> result = processFlowService.getNextProcess(cellType,processName);
        if(!result.isSuccess())
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        ProcessFlowView processInfo = result.getData();
        ProcessInfo myProcessInfo = processInfoService.selectByProcessCode(processName);
        if(null ==myProcessInfo)
            throw new BussinessException("当前工序在系统不存在"+processName);
        //==========================================================统计===================
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date dateDay = data.get(0).getOutStation();
        if(dateDay==null)
            dateDay = new Date();
        String day = dateFormat.format(dateDay);
        Long lineNo = data.get(0).getLineId();
        String processCode = data.get(0).getProcessName();
        String deviceNo =data.get(0).getDeviceNo();
        int ng = 0;
        int ok=0;
        //================================================================================
        List<String> ccs = new ArrayList<>();
        List<CellAttribute> attributes = new ArrayList<>();
        for(OCV c : data){
            Integer cellState = c.getCellState();
            BigDecimal k = c.getK1();
            if(c.getCellState() ==null)
                cellState = Constant.CellStates.OK.getValue();

            String processId = processInfo.getProcessId();

            if(CellStateUtils.NG.equals(CellStateUtils.getCellStateFirst(cellState))){
                if(filterCells!=null && filterCells.contains(c.getCellBarCode())){
                    //ngRetest++;
                }else
                {
                    ng++;
                }
                processId=null;
            }
            if(CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellState))){
                if(filterCells!=null && filterCells.contains(c.getCellBarCode())){
                    //okRetest++;
                }else {
                    ok++;
                }
            }
            if(StringUtil.isNoneEmpty(processId)){
                ccs.add(c.getCellBarCode());
            }
            CellAttribute cellAttribute = new CellAttribute();
            cellAttribute.setErrorCode(c.getErrorCode());
            cellAttribute.setRemark(c.getRemark());
            cellAttribute.setCellState(cellState);
            switch (tableName){
                case "Ocv1":
                    cellAttribute.setOcv1(c.getOCV());
                    cellAttribute.setIr1(c.getIMP());
                    cellAttribute.setK1(c.getK1());
                    break;
                case "Ocv2":
                    cellAttribute.setOcv2(c.getOCV());
                    cellAttribute.setIr2(c.getIMP());
                    cellAttribute.setK2(c.getK1());
                    break;
                case "Ocv3":
                    cellAttribute.setOcv3(c.getOCV());
                    cellAttribute.setIr3(c.getIMP());
                    cellAttribute.setK3(c.getK1());
                    break;
                case "Ocv4":
                    cellAttribute.setOcv4(c.getOCV());
                    cellAttribute.setIr4(c.getIMP());
                    cellAttribute.setK4(c.getK1());
                    break;
                case "Ocv5":
                    cellAttribute.setOcv5(c.getOCV());
                    cellAttribute.setIr5(c.getIMP());
                    cellAttribute.setK5(c.getK1());
                    break;
                case "Ocv6":
                    cellAttribute.setOcv6(c.getOCV());
                    cellAttribute.setIr6(c.getIMP());
                    cellAttribute.setK6(c.getK1());
                    break;
                case "Ocv7":
                    cellAttribute.setOcv7(c.getOCV());
                    cellAttribute.setIr7(c.getIMP());
                    cellAttribute.setK7(c.getK1());
                    break;
                case "Ocv8":
                    cellAttribute.setOcv8(c.getOCV());
                    cellAttribute.setIr8(c.getIMP());
                    cellAttribute.setK8(c.getK1());
                    break;
            }
            attributes.add(cellAttribute);
        }

        h =cellUploadService.batchUpdateProcess(processInfo.getProcessId(),ccs,myProcessInfo.getId());
        if(h<=0)
            throw new BussinessException(500, MessageFormat.format("OCV出站失败：托盘号[{0}]可能是当前电芯状态或者当前工序不是化，请检查", JSON.toJSONString(ccs)));
        h =cellAttributeMapper.batchUpdateByCellBarCode(attributes);
        if(h<=0)
            throw new BussinessException(500, MessageFormat.format("OCV出站失败：托盘号[{0}]可能是当前电芯状态或者当前工序不是化，请检查", JSON.toJSONString(ccs)));
        //更新托盘工艺,只要有一个电芯合格，便可以更新工艺

        if(ok>0)
            pltInfoService.updateTrayProcessCode(processInfo.getProcessId(),new Date(),"#",trayNo,myProcessInfo.getId());
        return h;
    }


    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int handInsertBatch(String tableName,List<OCV> data) {
        List<String> cellBarCodes = data.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());;
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        int count=ocvMapper.selectCountByCellBarCodes(tableName,cellBarCodes);
        if(count>0){
            return 1;
        }
        int h = ocvMapper.insertBatch(tableName,data);
        if(h<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return 1;
    }
}
