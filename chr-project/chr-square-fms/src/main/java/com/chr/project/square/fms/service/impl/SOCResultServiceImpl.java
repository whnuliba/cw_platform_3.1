package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.dto.SOCResultDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.CellFlowMappingMapper;
import com.chr.project.square.fms.mapper.CellUploadMapper;
import com.chr.project.square.fms.mapper.SOCResultDtsMapper;
import com.chr.project.square.fms.mapper.SOCResultMapper;
import com.chr.project.square.fms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SOCResultServiceImpl extends BaseLongServiceImpl<SOCResultMapper, SOCResult> implements SOCResultService {

    @Autowired
    private SOCResultMapper socResultMapper;
    @Autowired
    private SOCResultDtsMapper socResultDtsMapper;
    @Override
    protected SOCResultMapper mapper() {
        return socResultMapper;
    }

    @Autowired
    private CellUploadService cellUploadService;

    @Autowired
    private ProcessInfoService processInfoService;

    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;

    @Override
    protected SOCResult defaultModel() {
        return new SOCResult();
    }
    @Autowired
    private ProcessFlowService processFlowService;
    @Override
    public Page<SOCResult> getSOCResult(Page<SOCResultDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new SOCResultDto());
        List<SOCResult> lst =mapper().getSOCResult(page);
        int count = mapper().getSOCResultTotal(page);
        return Page.getPage(lst,count);
    }
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int insertBatch(List<SOCResult> hed, List<SOCResultDts> dts) {
        //long start = System.currentTimeMillis();
        if(hed==null || hed.size()==0)
            throw new BussinessException("SOC上传接口数据为空，请检查");
        List<String> cellBarCodes = hed.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        int count=socResultMapper.selectCountByCellBarCodes(cellBarCodes);
        if(count>0){
            socResultMapper.updateStatusByCellBarCodes(MyConstant.DeviceDataState.OLD.getValue(),cellBarCodes);
        }
        int h = socResultMapper.insertBatch(hed);
        if (h <= 0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        h = socResultDtsMapper.insertBatch(dts);
        if (h <= 0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);

        String processName = hed.get(0).getProcessName();
        String cellType = hed.get(0).getCellType();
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
        Date dateDay = hed.get(0).getOutStation();
        if(dateDay==null)
            dateDay = new Date();
        String day = dateFormat.format(dateDay);
        Long lineNo = hed.get(0).getLineId();
        String processCode = hed.get(0).getProcessName();
        String deviceNo =hed.get(0).getDeviceNo();
        int ng = 0;
        int ok=0;
        //================================================================================
        for(SOCResult c : hed){
            Integer cellState = c.getCellState();
            if(c.getCellState() ==null)
                cellState = Constant.CellStates.OK.getValue();
            //若是复测，不需要更新工序
            String processId = processInfo.getProcessId();
//            if(CellStateUtils.RT.equals(CellStateUtils.getCellStateFirst(cellState))
//                    ||(c.getRetest()!=null && c.getRetest()== Constant.ReTestState.RETEST.getValue()))
//            {
//                processId=null;
//            }
            //NG电芯不修改工序
            if(CellStateUtils.NG.equals(CellStateUtils.getCellStateFirst(cellState))){
                ng++;
                processId=null;
            }
            if(CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellState))){
                ok++;
            }
            h = cellUploadService.updateProcStateByBarCode(processId,c.getCellBarCode(),cellState,myProcessInfo.getId(),c.getErrorCode(),c.getRemark());
            if(h<=0)
                throw new BussinessException(500, MessageFormat.format("SOC出站失败：托盘号[{0}]可能是当前电芯状态或者当前工序不是化，请检查",c.getPltCode()));
        }
        try{
            if(ng!=0){
                //查询是否存在
                DailyEfficiencyStatistics dailyEfficiencyStatistics = dailyEfficiencyStatisticsService.selectByDayAndLineAndProcess(day,lineNo,processCode,deviceNo,Constant.CellStates.NG.getValue(),hed.get(0).getRetest(),dateDay);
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
                    dailyEfficiencyStatistics.setRetest(hed.get(0).getRetest());

                    daily =dailyEfficiencyStatisticsService.insert(dailyEfficiencyStatistics);
                }else{
                    dailyEfficiencyStatisticsService.IncreaseByDayAndLineAndProcess(ng,day,lineNo,processCode,deviceNo, Constant.CellStates.NG.getValue(),hed.get(0).getRetest(),dateDay);
                }
            }
            if(ok!=0){
                //查询是否存在
                DailyEfficiencyStatistics dailyEfficiencyStatistics = dailyEfficiencyStatisticsService.selectByDayAndLineAndProcess(day,lineNo,processCode,deviceNo, Constant.CellStates.OK.getValue(),hed.get(0).getRetest(),dateDay);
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
                    dailyEfficiencyStatistics.setRetest(hed.get(0).getRetest());

                    daily =dailyEfficiencyStatisticsService.insert(dailyEfficiencyStatistics);
                }else{
                    dailyEfficiencyStatisticsService.IncreaseByDayAndLineAndProcess(ok,day,lineNo,processCode,deviceNo,Constant.CellStates.OK.getValue(),hed.get(0).getRetest(),dateDay);
                }
            }
        }catch (Exception ex){
            LogUtils.getInstance(this.getClass()).error(ex.getMessage());
        }
        //long end = System.currentTimeMillis();
        //System.out.println("总消耗时间为==" + (end - start));
        return h;
    }
}
