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
import com.chr.project.square.fms.dto.ChargeResultDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.ChargeResultDtsMapper;
import com.chr.project.square.fms.mapper.ChargeResultMapper;
import com.chr.project.square.fms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/8/12 14:07
 * VERSION 1.0
 */
@Service
public class ChargeResultServiceImpl extends BaseLongServiceImpl<ChargeResultMapper, ChargeResult> implements ChargeResultService {
    @Autowired
    private ChargeResultMapper chargeResultMapper;
    @Autowired
    private ChargeResultDtsMapper chargeResultDtsMapper;

    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessInfoService processInfoService;

    @Autowired
    private ProcessFlowService processFlowService;
    @Override
    protected ChargeResultMapper mapper() {
        return chargeResultMapper;
    }

    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;
    @Override
    protected ChargeResult defaultModel() {
        return new ChargeResult();
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int insertBatch(List<ChargeResult> hed, List<ChargeResultDts> dts) {
       // long start =System.currentTimeMillis();

        if(hed==null || hed.size()==0)
            throw new BussinessException("化成上传接口数据为空，请检查");
        List<String> cellBarCodes = hed.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        int count=chargeResultMapper.selectCountByCellBarCodes(cellBarCodes);
        if(count>0){
            chargeResultMapper.updateStatusByCellBarCodes(MyConstant.DeviceDataState.OLD.getValue(),cellBarCodes);
        }

        int h = chargeResultMapper.insertBatch(hed);
        if(h<=0)
            throw new BussinessException(MessageFormat.format("化成出站失败：托盘号[{0}]保存化成数据失败，请检查",hed.get(0).getPltCode()));
        h = chargeResultDtsMapper.insertBatch(dts);
        if(h<=0)
            throw new BussinessException(MessageFormat.format("化成出站失败：托盘号[{0}]保存化成数据失败，请检查",hed.get(0).getPltCode()));
        String processName = hed.get(0).getProcessName();
        String cellType = hed.get(0).getCellType();
        //修改当前工艺
        /***
         * 通过当前工序获取下一个工序
         */
//        Result<List<ProcessFlowView>> listResult = processFlowService.getProcessFlows(cellType);
//        if(!listResult.isSuccess())
//            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
//        List<ProcessFlowView> flowViews = listResult.getData();
        Result<ProcessFlowView> result = processFlowService.getNextProcess(cellType,processName);
        if(!result.isSuccess())
            throw new BussinessException(MessageFormat.format("化成出站失败：托盘号[{0}]没有找到下一步工序，请检查",hed.get(0).getPltCode()));

        ProcessFlowView processInfo = result.getData();
        if(null ==processInfo)
            throw new BussinessException(MessageFormat.format("化成出站失败：托盘号[{0}]没有找到下一步工序，请检查",hed.get(0).getPltCode()));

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

        int ngRetest = 0;
        int okRetest = 0;
        //================================================================================
        for(ChargeResult c : hed){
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
                if(c.getRetest()!=null&& c.getRetest().equals(Constant.ReTestState.RETEST.getValue())){
                    ngRetest++;
                }else{
                    ng++;
                }
                processId=null;
            }
            if(CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellState))){
                if(c.getRetest()!=null&& c.getRetest().equals(Constant.ReTestState.RETEST.getValue())){
                    okRetest++;
                }else {
                    ok++;
                }

            }
            h = cellUploadService.updateProcStateByBarCode(processId,c.getCellBarCode(),cellState,myProcessInfo.getId(),c.getErrorCode(),c.getRemark());
            if(h<=0)
                throw new BussinessException(500,MessageFormat.format("化成出站失败：托盘号[{0}]可能是当前电芯状态或者当前工序不是化，请检查",c.getPltCode()));
        }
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
       // long end =System.currentTimeMillis();
       // System.out.println("总消耗时间为=="+(end-start));
        return h;
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int insertBatch(List<ChargeResult> hed) {
        int h = chargeResultMapper.insertBatch(hed);
        if(h<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return  h;
    }
    @Override
    public Page<ChargeResult> getChargeResult(Page<ChargeResultDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new ChargeResultDto());
        List<ChargeResult> lst =mapper().getChargeResult(page);
        int count = mapper().getChargeResultTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int handInsertBatch(List<ChargeResult> hed, List<ChargeResultDts> dts) {
        if(hed==null || hed.size()==0)
            throw new BussinessException("化成上传接口数据为空，请检查");
        List<String> cellBarCodes = hed.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        int count=chargeResultMapper.selectCountByCellBarCodes(cellBarCodes);
        if(count>0){
           return 0;
        }
        int h = chargeResultMapper.insertBatch(hed);
        if(h<=0)
            throw new BussinessException(MessageFormat.format("化成出站失败：托盘号[{0}]保存化成数据失败，请检查",hed.get(0).getPltCode()));
        h = chargeResultDtsMapper.insertBatch(dts);
        if(h<=0)
            throw new BussinessException(MessageFormat.format("化成出站失败：托盘号[{0}]保存化成数据失败，请检查",hed.get(0).getPltCode()));
       return 0;
    }
}
