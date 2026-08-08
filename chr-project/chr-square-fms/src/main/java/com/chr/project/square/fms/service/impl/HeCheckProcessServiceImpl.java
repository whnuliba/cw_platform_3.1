package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.dto.HeCheckProcessDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.CellFlowMappingMapper;
import com.chr.project.square.fms.mapper.CellUploadMapper;
import com.chr.project.square.fms.mapper.HeCheckProcessMapper;
import com.chr.project.square.fms.mapper.OneLiquidProcessMapper;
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

@Service
public class HeCheckProcessServiceImpl extends BaseLongServiceImpl<HeCheckProcessMapper, HeCheckProcess> implements HeCheckProcessService {

    @Autowired
    private HeCheckProcessMapper heCheckProcessMapper;

    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Override
    protected HeCheckProcessMapper mapper() {
        return heCheckProcessMapper;
    }
    @Autowired
    private CellUploadMapper cellUploadMapper;
    @Autowired
    private CellFlowMappingMapper cellFlowMappingMapper;
    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;

    @Autowired
    private CellFlowTrackService cellFlowTrackService;
    @Override
    protected HeCheckProcess defaultModel() {
        return new HeCheckProcess();
    }

    @Override
    public Page<HeCheckProcess> getHeCheckProcess(Page<HeCheckProcessDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new HeCheckProcessDto());
        List<HeCheckProcess> lst =mapper().getHeCheckProcess(page);
        int count = mapper().getHeCheckProcessTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int save(HeCheckProcess heCheckProcess) {
        //查询电芯
        //获取电芯型号
        CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(heCheckProcess.getCellBarCode());
        if(cellUploadView==null)
            throw  new BussinessException(MessageFormat.format("当前电芯{0}在系统不存在",heCheckProcess.getCellBarCode()));
        String cellType = cellUploadView.getCellType();

        Result<ProcessFlowView> result = processFlowService.getNextProcess(cellType,heCheckProcess.getProcessName());
        if(!result.isSuccess())
            throw new BussinessException(result.getMessage());
        ProcessFlowView processFlowView = result.getData();
        //获取工序
        ProcessInfo processInfo =  processInfoService.selectByProcessCode(heCheckProcess.getProcessName());
        if(processInfo==null)
            throw new BussinessException(MessageFormat.format("当前工序{0}不存在",heCheckProcess.getProcessName()));
        heCheckProcess.setProcessId(processInfo.getId());
        heCheckProcess.setLineId(cellUploadView.getLineId());
        heCheckProcess.setCellType(cellType);
        heCheckProcess.setFlowVersion(processFlowView.getFlowVersion());
        //获取出入站时间、以及工序
        heCheckProcess.setId(BaseUtil.getLongId());
        heCheckProcess.saveInit();
        //更新电芯当前的工艺
        Integer cellState = heCheckProcess.getCellState();
        if(cellState==null || cellState==0)
            cellState = cellUploadView.getCellState();
        int i = 0;
        if(cellState>=200 && cellState<300)
            i = cellUploadMapper.updateProcStateByBarCode(null,heCheckProcess.getCellBarCode(),cellState,heCheckProcess.getProcessId(),heCheckProcess.getErrorCode(),heCheckProcess.getRemark());
        else if(cellState>=100 && cellState<200)
            i = cellUploadMapper.updateProcStateByBarCode(processFlowView.getProcessId(),heCheckProcess.getCellBarCode(),cellState,heCheckProcess.getProcessId(),heCheckProcess.getErrorCode(),heCheckProcess.getRemark());
        if(i!=1)
            throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        i = heCheckProcessMapper.insert(heCheckProcess);
        if(i<=0)
            throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        return i;
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int batchSave(List<HeCheckProcess> heCheckProcesses) {
        if(heCheckProcesses==null || heCheckProcesses.size()==0)
            throw new BussinessException("氦检上传接口数据为空，请检查");
        List<String> cellBarCodes = heCheckProcesses.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        int count=heCheckProcessMapper.selectCountByCellBarCodes(cellBarCodes);
        int retest = Constant.ReTestState.NORMAL.getValue();
        if(count>0){
            retest=Constant.ReTestState.RETEST.getValue();
            heCheckProcesses.forEach(c->c.setRetest(Constant.ReTestState.RETEST.getValue()));
            heCheckProcessMapper.updateStatusByCellBarCodes(MyConstant.DeviceDataState.OLD.getValue(),cellBarCodes);
        }
        int staticCellState = 0;

        for (HeCheckProcess heCheckProcess :heCheckProcesses){
            //查询电芯
            //获取电芯型号
            CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(heCheckProcess.getCellBarCode());
            if(cellUploadView==null)
                throw  new BussinessException(MessageFormat.format("当前电芯{0}在系统不存在",heCheckProcess.getCellBarCode()));
            if(!StringUtil.isNoneEmpty(heCheckProcess.getProcessName()))
                throw  new BussinessException(MessageFormat.format("当前电芯{0}工序名称（processName）为空",heCheckProcess.getCellBarCode()));

            //判断工序是否相同
            if(!heCheckProcess.getProcessName().equals(cellUploadView.getProcessCode()))
                throw new BussinessException(MessageFormat.format("工序异常当前系统记录的工序是{0},氦检上报的工序{1}",cellUploadView.getProcessCode(),heCheckProcess.getProcessName()));


            String cellType = cellUploadView.getCellType();

            Result<ProcessFlowView> result = processFlowService.getNextProcess(cellType,heCheckProcess.getProcessName());
            if(!result.isSuccess())
                throw new BussinessException(result.getMessage());
            ProcessFlowView processFlowView = result.getData();
            //获取工序
            ProcessInfo processInfo =  processInfoService.selectByProcessCode(heCheckProcess.getProcessName());
            if(processInfo == null)
                throw  new BussinessException(MessageFormat.format("工序{0}在系统不存在",heCheckProcess.getProcessName()));

            heCheckProcess.setProcessId(processInfo.getId());
            heCheckProcess.setFlowVersion(processFlowView.getFlowVersion());
            heCheckProcess.setLineId(cellUploadView.getLineId());
            heCheckProcess.setCellType(cellType);
            heCheckProcess.setLotNo(cellUploadView.getLotNo());
            heCheckProcess.setWorkNo(cellUploadView.getOrderNo());
            //获取出入站时间、以及工序
            heCheckProcess.setId(BaseUtil.getLongId());
            heCheckProcess.saveInit();
            //更新电芯当前的工艺
            Integer cellState = heCheckProcess.getCellState();
            if(cellState==null || cellState==0)
                cellState = cellUploadView.getCellState();
            int i = 0;
            if(CellStateUtils.NG.equals(CellStateUtils.getCellStateFirst(cellState))) {
                staticCellState = Constant.CellStates.NG.getValue();
                i = cellUploadMapper.updateProcStateByBarCode(null, heCheckProcess.getCellBarCode(), cellState, heCheckProcess.getProcessId(), heCheckProcess.getErrorCode(), heCheckProcess.getRemark());
            }
            else {
                i = cellUploadMapper.updateProcStateByBarCode(processFlowView.getProcessId(),heCheckProcess.getCellBarCode(),cellState,heCheckProcess.getProcessId(),heCheckProcess.getErrorCode(),heCheckProcess.getRemark());
            }
            if(i!=1)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
            i = heCheckProcessMapper.insert(heCheckProcess);
            if(i<=0)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);

            if(CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellState))){
                staticCellState=Constant.CellStates.OK.getValue();
            }
            //统计效率
            if(staticCellState!=0){
                //查询是否存在
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date dateDay = heCheckProcess.getOutStation();
                if(dateDay==null)
                    dateDay = new Date();
                String day = dateFormat.format(dateDay);
                Long lineNo = cellUploadView.getLineId();
                String processCode = heCheckProcess.getProcessName();
                String deviceNo =heCheckProcess.getDeviceNo();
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
                    dailyEfficiencyStatistics.setRetest(retest);
                    dailyEfficiencyStatistics.setMyDateTime(dateDay);
                    daily =dailyEfficiencyStatisticsService.insert(dailyEfficiencyStatistics);
                }else{
                    dailyEfficiencyStatisticsService.IncreaseByDayAndLineAndProcess(1,day,lineNo,processCode,deviceNo,staticCellState,retest,dateDay);
                }
            }
        }
        return 1;
    }
}
