package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.MyObjectUtils;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.dto.CellResultUpdateDto;
import com.chr.project.square.fms.dto.OCV2Dto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.OCV1Mapper;
import com.chr.project.square.fms.mapper.OCV2Mapper;
import com.chr.project.square.fms.pojo.OCV1Po;
import com.chr.project.square.fms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OCV2ServiceImpl extends BaseLongServiceImpl<OCV2Mapper, OCV2> implements OCV2Service {

    @Autowired
    private OCV2Mapper ocv2Mapper;

    @Autowired
    private OCV1Mapper ocv1Mapper;

    @Override
    protected OCV2Mapper mapper() {
        return ocv2Mapper;
    }
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;
    @Override
    protected OCV2 defaultModel() {
        return new OCV2();
    }

    @Override
    public Page<OCV2> getOCV2(Page<OCV2Dto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new OCV2Dto());
        List<OCV2> lst =mapper().getOCV2(page);
        int count = mapper().getOCV2Total(page);
        return Page.getPage(lst,count);
    }
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int insertBatch(List<OCV2> data) {
       // long start =System.currentTimeMillis();
        List<String> cellBarCodes = data.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        List<String> filterCells =ocv2Mapper.selectCellsByCellBarCodes(cellBarCodes);
        if(filterCells!=null && filterCells.size()>0){
            data.forEach(c->{
                if(filterCells.contains(c.getCellBarCode()))
                {
                    c.setRetest(Constant.ReTestState.RETEST.getValue());
                }
            });
            ocv2Mapper.updateStatusByCellBarCodes(MyConstant.DeviceDataState.OLD.getValue(),filterCells);
        }
        int h = ocv2Mapper.insertBatch(data);
        if(h<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        String processName = data.get(0).getProcessName();
        String cellType = data.get(0).getCellType();
        //获取OCV1的值
        List<OCV1Po> ocv1Pos = null;
        /***
         *若需要上位计算K值 则在此处理
         */
        ocv1Pos =ocv1Mapper.findOcv1ByCellBarCodes(cellBarCodes);
        Map<String, OCV1Po> map = null;
        if(ocv1Pos!=null && ocv1Pos.size()!=0)
            map = ocv1Pos.stream().collect(Collectors.toMap(c1-> c1.getCellBarCode(),c2->c2,(k1,k2)->k2));
        //修改当前工艺
        //通过当前工序获取下一个工序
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

        int ngRetest = 0;
        int okRetest = 0;
        //================================================================================
        for(OCV2 c : data){
            Integer cellState = c.getCellState();
            BigDecimal k = c.getK1();
            if(c.getCellState() ==null)
                cellState = Constant.CellStates.OK.getValue();
            //判断是否存在k值
            if(k==null && map!=null && map.containsKey(c.getCellBarCode())
              && CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellState))){
                OCV1Po po = map.get(c.getCellBarCode());
                BigDecimal v1 = po.getOCV();
                BigDecimal v2 = c.getOCV();
                Date d1=po.getOutStation();
                Date d2=c.getOutStation();
                k = MyObjectUtils.kValue(v1,v2,d1,d2);
            }
            //若是复测，不需要更新工序
            String processId = processInfo.getProcessId();
//            if(CellStateUtils.RT.equals(CellStateUtils.getCellStateFirst(cellState))
//                    ||(c.getRetest()!=null && c.getRetest()== Constant.ReTestState.RETEST.getValue()))
//            {
//                processId=null;
//            }
            //NG电芯不修改工序
            if(CellStateUtils.NG.equals(CellStateUtils.getCellStateFirst(cellState))){
                if(filterCells!=null && filterCells.contains(c.getCellBarCode())){
                    ngRetest++;
                }else
                {
                    ng++;
                }
                processId=null;
            }
            if(CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellState))){
                if(filterCells!=null && filterCells.contains(c.getCellBarCode())){
                    okRetest++;
                }else {
                    ok++;
                }
            }
//            else
//              h = cellUploadService.updateProcStateByBarCode(processInfo.getProcessId(),c.getCellBarCode(),cellState,myProcessInfo.getId(),c.getErrorCode(),c.getRemark());
            CellResultUpdateDto cellResultUpdateDto =new CellResultUpdateDto();
            cellResultUpdateDto.setNewCellState(cellState);
            cellResultUpdateDto.setOcv2(c.getOCV());
            cellResultUpdateDto.setErrorCode(c.getErrorCode());
            cellResultUpdateDto.setNewProcessId(processId);
            cellResultUpdateDto.setK1(k);
            cellResultUpdateDto.setRemark(c.getRemark());
            cellResultUpdateDto.setIr2(c.getIMP());
            cellResultUpdateDto.setOldProcessId(myProcessInfo.getId());
            cellResultUpdateDto.setCellBarCode(c.getCellBarCode());
            h = cellUploadService.updateNormalByCellBarCode(cellResultUpdateDto);
           // h = cellUploadService.updateProcStateAndK1ByBarCode(k,processId,c.getCellBarCode(),cellState,myProcessInfo.getId(),c.getErrorCode(),c.getRemark());
            if(h<=0)
                throw new BussinessException(500, MessageFormat.format("OCV2补电出站失败：托盘号[{0}]可能是当前电芯状态或者当前工序不是化，请检查",c.getTrayCode()));
        }
        //效率统计
        //效率统计
        try{
            int myRetest = Constant.ReTestState.NORMAL.getValue();
            if(ng!=0 || ngRetest!=0){
                if(ng!=0){
                    //查询是否存在
                    DailyEfficiencyStatistics dailyEfficiencyStatistics = dailyEfficiencyStatisticsService.selectByDayAndLineAndProcess(day,lineNo,processCode,deviceNo,Constant.CellStates.NG.getValue(),myRetest,dateDay);
                    int daily = 1;
                    if(dailyEfficiencyStatistics==null){
                        //创建记录
                        dailyEfficiencyStatistics = new DailyEfficiencyStatistics();
                        dailyEfficiencyStatistics.setCellState(Constant.CellStates.NG.getValue());
                        dailyEfficiencyStatistics.setDay(day);
                        dailyEfficiencyStatistics.setId(BaseUtil.getLongId());
                        dailyEfficiencyStatistics.setDeviceNo(deviceNo);
                        dailyEfficiencyStatistics.setProcessCode(processCode);
                        dailyEfficiencyStatistics.setLineNo(lineNo);
                        dailyEfficiencyStatistics.setIncrease(ng);
                        dailyEfficiencyStatistics.setStatus(0);
                        dailyEfficiencyStatistics.setMyDateTime(dateDay);
                        dailyEfficiencyStatistics.setRetest(myRetest);
                        daily =dailyEfficiencyStatisticsService.insert(dailyEfficiencyStatistics);
                    }else{
                        dailyEfficiencyStatisticsService.IncreaseByDayAndLineAndProcess(ng,day,lineNo,processCode,deviceNo, Constant.CellStates.NG.getValue(),myRetest,dateDay);
                    }
                }
                if(ngRetest!=0){
                    //查询是否存在
                    myRetest = Constant.ReTestState.RETEST.getValue();
                    DailyEfficiencyStatistics dailyEfficiencyStatistics = dailyEfficiencyStatisticsService.selectByDayAndLineAndProcess(day,lineNo,processCode,deviceNo,Constant.CellStates.NG.getValue(),myRetest,dateDay);
                    int daily = 1;
                    if(dailyEfficiencyStatistics==null){
                        //创建记录
                        dailyEfficiencyStatistics = new DailyEfficiencyStatistics();
                        dailyEfficiencyStatistics.setCellState(Constant.CellStates.NG.getValue());
                        dailyEfficiencyStatistics.setDay(day);
                        dailyEfficiencyStatistics.setId(BaseUtil.getLongId());
                        dailyEfficiencyStatistics.setDeviceNo(deviceNo);
                        dailyEfficiencyStatistics.setProcessCode(processCode);
                        dailyEfficiencyStatistics.setLineNo(lineNo);
                        dailyEfficiencyStatistics.setIncrease(ngRetest);
                        dailyEfficiencyStatistics.setStatus(0);
                        dailyEfficiencyStatistics.setMyDateTime(dateDay);
                        dailyEfficiencyStatistics.setRetest(myRetest);

                        daily =dailyEfficiencyStatisticsService.insert(dailyEfficiencyStatistics);
                    }else{
                        dailyEfficiencyStatisticsService.IncreaseByDayAndLineAndProcess(ngRetest,day,lineNo,processCode,deviceNo, Constant.CellStates.NG.getValue(),myRetest,dateDay);
                    }
                }

            }
            if(ok!=0 || okRetest!=0){
                myRetest = Constant.ReTestState.NORMAL.getValue();
                if(ok!=0){
                    //查询是否存在
                    DailyEfficiencyStatistics dailyEfficiencyStatistics = dailyEfficiencyStatisticsService.selectByDayAndLineAndProcess(day,lineNo,processCode,deviceNo, Constant.CellStates.OK.getValue(),myRetest,dateDay);
                    int daily = 1;
                    if(dailyEfficiencyStatistics==null){
                        //创建记录
                        dailyEfficiencyStatistics = new DailyEfficiencyStatistics();
                        dailyEfficiencyStatistics.setCellState(Constant.CellStates.OK.getValue());
                        dailyEfficiencyStatistics.setDay(day);
                        dailyEfficiencyStatistics.setId(BaseUtil.getLongId());
                        dailyEfficiencyStatistics.setDeviceNo(deviceNo);
                        dailyEfficiencyStatistics.setProcessCode(processCode);
                        dailyEfficiencyStatistics.setLineNo(lineNo);
                        dailyEfficiencyStatistics.setIncrease(ok);
                        dailyEfficiencyStatistics.setStatus(0);
                        dailyEfficiencyStatistics.setMyDateTime(dateDay);
                        dailyEfficiencyStatistics.setRetest(myRetest);
                        daily =dailyEfficiencyStatisticsService.insert(dailyEfficiencyStatistics);
                    }else{
                        dailyEfficiencyStatisticsService.IncreaseByDayAndLineAndProcess(ok,day,lineNo,processCode,deviceNo,Constant.CellStates.OK.getValue(),myRetest,dateDay);
                    }
                }
                if(okRetest!=0){
                    myRetest = Constant.ReTestState.RETEST.getValue();
                    //查询是否存在
                    DailyEfficiencyStatistics dailyEfficiencyStatistics = dailyEfficiencyStatisticsService.selectByDayAndLineAndProcess(day,lineNo,processCode,deviceNo, Constant.CellStates.OK.getValue(),myRetest,dateDay);
                    int daily = 1;
                    if(dailyEfficiencyStatistics==null){
                        //创建记录
                        dailyEfficiencyStatistics = new DailyEfficiencyStatistics();
                        dailyEfficiencyStatistics.setCellState(Constant.CellStates.OK.getValue());
                        dailyEfficiencyStatistics.setDay(day);
                        dailyEfficiencyStatistics.setId(BaseUtil.getLongId());
                        dailyEfficiencyStatistics.setDeviceNo(deviceNo);
                        dailyEfficiencyStatistics.setProcessCode(processCode);
                        dailyEfficiencyStatistics.setLineNo(lineNo);
                        dailyEfficiencyStatistics.setIncrease(okRetest);
                        dailyEfficiencyStatistics.setStatus(0);
                        dailyEfficiencyStatistics.setMyDateTime(dateDay);
                        dailyEfficiencyStatistics.setRetest(myRetest);
                        daily =dailyEfficiencyStatisticsService.insert(dailyEfficiencyStatistics);
                    }else{
                        dailyEfficiencyStatisticsService.IncreaseByDayAndLineAndProcess(okRetest,day,lineNo,processCode,deviceNo,Constant.CellStates.OK.getValue(),myRetest,dateDay);
                    }
                }

            }
        }catch (Exception ex){
            LogUtils.getInstance(this.getClass()).error(ex.getMessage());
        }
        //long end =System.currentTimeMillis();
        //System.out.println("批量插入OCV2 总消耗时间为=="+(end-start));
        return h;
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int handInsertBatch(List<OCV2> data) {
        List<String> cellBarCodes = data.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());;
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        int count=ocv2Mapper.selectCountByCellBarCodes(cellBarCodes);
        if(count>0){
            return 1;
        }
        int h = ocv2Mapper.insertBatch(data);
        if(h<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return 1;
    }
}