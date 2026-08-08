package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.MyObjectUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.dto.CellResultUpdateDto;
import com.chr.project.square.fms.dto.TwoLiquidProcessDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.CellFlowMappingMapper;
import com.chr.project.square.fms.mapper.CellUploadMapper;
import com.chr.project.square.fms.mapper.TwoLiquidProcessMapper;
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
 * @date 2021/6/30 8:29
 * VERSION 1.0
 */
@Service
public class TwoLiquidProcessServiceImpl extends BaseLongServiceImpl<TwoLiquidProcessMapper, TwoLiquidProcess> implements TwoLiquidProcessService {
    @Autowired
    private TwoLiquidProcessMapper twoLiquidProcessMapper;

    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;
    @Override
    protected TwoLiquidProcessMapper mapper() {
        return twoLiquidProcessMapper;
    }

    @Autowired
    private CellUploadMapper cellUploadMapper;
    @Override
    protected TwoLiquidProcess defaultModel() {
        return new TwoLiquidProcess();
    }

    @Override
    public Page<TwoLiquidProcess> getTwoLiquidProcess(Page<TwoLiquidProcessDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new TwoLiquidProcessDto());
        List<TwoLiquidProcess> lst =mapper().getTwoLiquidProcess(page);
        int count = mapper().getTwoLiquidProcessTotal(page);
        return Page.getPage(lst,count);
    }

    /**
     * 一次注的更新工序
     * @param twoLiquidProcess
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int save(TwoLiquidProcess twoLiquidProcess) {
        //查询电芯
        //获取电芯型号
        CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(twoLiquidProcess.getCellBarCode());
        if(cellUploadView==null)
            throw  new BussinessException(MessageFormat.format("当前电芯{0}在系统不存在",twoLiquidProcess.getCellBarCode()));
        String cellType = cellUploadView.getCellType();

        Result<ProcessFlowView> result = processFlowService.getNextProcess(cellType,twoLiquidProcess.getProcessName());
        if(!result.isSuccess())
            throw new BussinessException(result.getMessage());
        ProcessFlowView processFlowView = result.getData();
        //获取工序
        ProcessInfo processInfo =  processInfoService.selectByProcessCode(twoLiquidProcess.getProcessName());
        twoLiquidProcess.setProcessId(processInfo.getId());
        twoLiquidProcess.setCellType(cellType);
        twoLiquidProcess.setFlowVersion(processFlowView.getFlowVersion());
        twoLiquidProcess.setLineId(cellUploadView.getLineId());
        //获取出入站时间、以及工序
        twoLiquidProcess.setId(BaseUtil.getLongId());
        twoLiquidProcess.saveInit();
        //更新电芯当前的工艺
        Integer cellState = twoLiquidProcess.getCellState();
        if(cellState==null || cellState==0)
            cellState = cellUploadView.getCellState();
        int i = 0;
        if(cellState>=200 && cellState<300)
            i = cellUploadMapper.updateProcStateByBarCode(null,twoLiquidProcess.getCellBarCode(),cellState,twoLiquidProcess.getProcessId(),twoLiquidProcess.getErrorCode(),twoLiquidProcess.getRemark());
        else if(cellState>=100 && cellState<200)
            i = cellUploadMapper.updateProcStateByBarCode(processFlowView.getProcessId(),twoLiquidProcess.getCellBarCode(),cellState,twoLiquidProcess.getProcessId(),twoLiquidProcess.getErrorCode(),twoLiquidProcess.getRemark());
        if(i!=1)
            throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        i = twoLiquidProcessMapper.insert(twoLiquidProcess);
        if(i<=0)
            throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        return i;
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int batchSave(List<TwoLiquidProcess> twoLiquidProcesses) {
        if(twoLiquidProcesses==null || twoLiquidProcesses.size()==0)
            throw new BussinessException("二次注液上传接口数据为空，请检查");
        /**获取当前当前接受数据所有电芯条码*/
        List<String> cellBarCodes = twoLiquidProcesses.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        /**通过电芯条码查询是否有二次注液信息*/
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        int count=twoLiquidProcessMapper.selectCountByCellBarCodes(cellBarCodes);
        /**查询存在电芯有二次注液信息时，修改之前二次注液信息状态为OLD，改情况一般在复测时发生*/
        int retest = Constant.ReTestState.NORMAL.getValue();
        if(count>0){
            retest=Constant.ReTestState.RETEST.getValue();
            twoLiquidProcesses.forEach(c->c.setRetest(Constant.ReTestState.RETEST.getValue()));
            twoLiquidProcessMapper.updateStatusByCellBarCodes(MyConstant.DeviceDataState.OLD.getValue(),cellBarCodes);
        }
        for (TwoLiquidProcess twoLiquidProcess :twoLiquidProcesses){
            //查询电芯
            //获取电芯型号
            CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(twoLiquidProcess.getCellBarCode());
            if(cellUploadView==null)
                throw  new BussinessException(MessageFormat.format("当前电芯{0}在系统不存在",twoLiquidProcess.getCellBarCode()));
            if(!StringUtil.isNoneEmpty(twoLiquidProcess.getProcessName()))
                throw  new BussinessException(MessageFormat.format("当前电芯{0}工序名称（processName）为空",twoLiquidProcess.getCellBarCode()));
            //判断工序是否相同
            if(!twoLiquidProcess.getProcessName().equals(cellUploadView.getProcessCode()))
                throw new BussinessException(MessageFormat.format("工序异常当前系统记录的工序是{0},注液上报的工序{1}",cellUploadView.getProcessCode(),twoLiquidProcess.getProcessName()));

            String cellType = cellUploadView.getCellType();
            Result<ProcessFlowView> result = processFlowService.getNextProcess(cellType,twoLiquidProcess.getProcessName());
            if(!result.isSuccess())
                throw new BussinessException(result.getMessage());
            ProcessFlowView processFlowView = result.getData();
            //获取工序
            ProcessInfo processInfo =  processInfoService.selectByProcessCode(twoLiquidProcess.getProcessName());
            if(processInfo == null)
                throw  new BussinessException(MessageFormat.format("工序{0}在系统不存在",twoLiquidProcess.getProcessName()));
            twoLiquidProcess.setProcessId(processInfo.getId());
            twoLiquidProcess.setFlowVersion(processFlowView.getFlowVersion());
            twoLiquidProcess.setLineId(cellUploadView.getLineId());
            twoLiquidProcess.setCellType(cellType);
            twoLiquidProcess.setLotNo(cellUploadView.getLotNo());
            twoLiquidProcess.setWorkNo(cellUploadView.getOrderNo());

            //获取出入站时间、以及工序
            twoLiquidProcess.setId(BaseUtil.getLongId());
            twoLiquidProcess.saveInit();
            //更新电芯当前的工艺
            Integer cellState = twoLiquidProcess.getCellState();
            if(cellState==null || cellState==0)
                cellState = cellUploadView.getCellState();
            int i = 0;
            CellResultUpdateDto cellResultUpdateDto =new CellResultUpdateDto();
            cellResultUpdateDto.setNewCellState(cellState);
            cellResultUpdateDto.setErrorCode(twoLiquidProcess.getErrorCode());
            cellResultUpdateDto.setRemark(twoLiquidProcess.getRemark());
            cellResultUpdateDto.setOldProcessId(twoLiquidProcess.getProcessId());
            cellResultUpdateDto.setSecondInjectWeight(twoLiquidProcess.getCellAfterWeight());
            cellResultUpdateDto.setCellBarCode(twoLiquidProcess.getCellBarCode());
            int staticCellState = 0;

            if(CellStateUtils.NG.equals(CellStateUtils.getCellStateFirst(cellState))){
                staticCellState = Constant.CellStates.NG.getValue();
                i = cellUploadService.updateNormalByCellBarCode(cellResultUpdateDto);
                //i = cellUploadMapper.updateProcStateByBarCode(null,twoLiquidProcess.getCellBarCode(),cellState,twoLiquidProcess.getProcessId(),twoLiquidProcess.getErrorCode(),twoLiquidProcess.getRemark());
            }
            else{
                cellResultUpdateDto.setNewProcessId(processFlowView.getProcessId());
                i = cellUploadService.updateNormalByCellBarCode(cellResultUpdateDto);
                //i = cellUploadMapper.updateProcStateByBarCode(processFlowView.getProcessId(),twoLiquidProcess.getCellBarCode(),cellState,twoLiquidProcess.getProcessId(),twoLiquidProcess.getErrorCode(),twoLiquidProcess.getRemark());
            }
            if(CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellState))){
                staticCellState = Constant.CellStates.OK.getValue();
            }
            if(i!=1)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
            i = twoLiquidProcessMapper.insert(twoLiquidProcess);
            if(i<=0)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
            //统计效率
            if(staticCellState!=0){
                //查询是否存在
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date dateDay = twoLiquidProcess.getOutStation();
                if(dateDay==null)
                    dateDay = new Date();
                String day = dateFormat.format(dateDay);
                Long lineNo = cellUploadView.getLineId();
                String processCode = twoLiquidProcess.getProcessName();
                String deviceNo =twoLiquidProcess.getDeviceNo();
                DailyEfficiencyStatistics dailyEfficiencyStatistics = dailyEfficiencyStatisticsService.selectByDayAndLineAndProcess(day,lineNo,processCode,deviceNo,staticCellState,retest,dateDay);
                int daily = 1;
                if(dailyEfficiencyStatistics==null){
                    //创建记录
                    dailyEfficiencyStatistics = new DailyEfficiencyStatistics();
                    dailyEfficiencyStatistics.setCellState(staticCellState);
                    dailyEfficiencyStatistics.setDay(day);
                    dailyEfficiencyStatistics.setId(BaseUtil.getLongId());
                    dailyEfficiencyStatistics.setDeviceNo(deviceNo);
                    dailyEfficiencyStatistics.setProcessCode(processCode);
                    dailyEfficiencyStatistics.setLineNo(lineNo);
                    dailyEfficiencyStatistics.setIncrease(1);
                    dailyEfficiencyStatistics.setStatus(0);
                    dailyEfficiencyStatistics.setMyDateTime(dateDay);
                    dailyEfficiencyStatistics.setRetest(retest);
                    daily =dailyEfficiencyStatisticsService.insert(dailyEfficiencyStatistics);
                }else{
                    dailyEfficiencyStatisticsService.IncreaseByDayAndLineAndProcess(1,day,lineNo,processCode,deviceNo,staticCellState,retest,dateDay);
                }
            }
        }
        return 1;
    }
}
