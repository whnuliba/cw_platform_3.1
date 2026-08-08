package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.dto.LaserWeldDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.CellFlowMappingMapper;
import com.chr.project.square.fms.mapper.CellUploadMapper;
import com.chr.project.square.fms.mapper.LaserWeldMapper;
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
public class LaserWeldServiceImpl extends BaseLongServiceImpl<LaserWeldMapper, LaserWeld> implements LaserWeldService {

    @Autowired
    private LaserWeldMapper laserWeldMapper;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Override
    protected LaserWeldMapper mapper() {
        return laserWeldMapper;
    }
    @Autowired
    private CellUploadMapper cellUploadMapper;
    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;
    @Override
    protected LaserWeld defaultModel() {
        return new LaserWeld();
    }

    @Override
    public Page<LaserWeld> getLaserWeld(Page<LaserWeldDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new LaserWeldDto());
        List<LaserWeld> lst =mapper().getLaserWeld(page);
        int count = mapper().getLaserWeldTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int save(LaserWeld laserWeld) {
        //查询电芯
        //获取电芯型号
        CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(laserWeld.getCellBarCode());
        if(cellUploadView==null)
            throw  new BussinessException(MessageFormat.format("当前电芯{0}在系统不存在",laserWeld.getCellBarCode()));
        String cellType = cellUploadView.getCellType();

        Result<ProcessFlowView> result = processFlowService.getNextProcess(cellType,laserWeld.getProcessName());
        if(!result.isSuccess())
            throw new BussinessException(result.getMessage());
        ProcessFlowView processFlowView = result.getData();
        //获取工序
        ProcessInfo processInfo =  processInfoService.selectByProcessCode(laserWeld.getProcessName());
        laserWeld.setFlowVersion(processFlowView.getFlowVersion());
        laserWeld.setLineId(cellUploadView.getLineId());
        laserWeld.setCellType(cellType);
        //获取出入站时间、以及工序
        laserWeld.setId(BaseUtil.getLongId());
        laserWeld.saveInit();
        //更新电芯当前的工艺
        Integer cellState = laserWeld.getCellState();
        if(cellState==null || cellState==0)
            cellState = cellUploadView.getCellState();
        int i = 0;
        if(cellState>=200 && cellState<300)
            i = cellUploadMapper.updateProcStateByBarCode(null,laserWeld.getCellBarCode(),cellState,processInfo.getId(),laserWeld.getErrorCode(),laserWeld.getRemark());
        else if(cellState>=100 && cellState<200)
            i = cellUploadMapper.updateProcStateByBarCode(processFlowView.getProcessId(),laserWeld.getCellBarCode(),cellState,processInfo.getId(),laserWeld.getErrorCode(),laserWeld.getRemark());
        if(i!=1)
            throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        i = laserWeldMapper.insert(laserWeld);
        if(i<=0)
            throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        return i;
    }
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int batchSave(List<LaserWeld> laserWelds) {
        if(laserWelds==null || laserWelds.size()==0)
            throw new BussinessException("焊机上传接口数据为空，请检查");
        List<String> cellBarCodes = laserWelds.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        int count=laserWeldMapper.selectCountByCellBarCodes(cellBarCodes);
        int retest = Constant.ReTestState.NORMAL.getValue();
        if(count>0){
            retest=Constant.ReTestState.RETEST.getValue();
            laserWelds.forEach(c->c.setRetest(Constant.ReTestState.RETEST.getValue()));
            laserWeldMapper.updateStatusByCellBarCodes(MyConstant.DeviceDataState.OLD.getValue(),cellBarCodes);
        }
        int staticCellState = 0;
        for (LaserWeld laserWeld :laserWelds){

            //查询电芯
            //获取电芯型号
            CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(laserWeld.getCellBarCode());
            if(cellUploadView==null)
                throw  new BussinessException(MessageFormat.format("当前电芯{0}在系统不存在",laserWeld.getCellBarCode()));
            if(!StringUtil.isNoneEmpty(laserWeld.getProcessName()))
                throw  new BussinessException(MessageFormat.format("当前电芯{0}工序名称（processName）为空",laserWeld.getCellBarCode()));

            //判断工序是否相同
            if(!laserWeld.getProcessName().equals(cellUploadView.getProcessCode()))
                throw new BussinessException(MessageFormat.format("工序异常当前系统记录的工序是{0},焊接上报的工序{1}",cellUploadView.getProcessCode(),laserWeld.getProcessName()));

            String cellType = cellUploadView.getCellType();

            Result<ProcessFlowView> result = processFlowService.getNextProcess(cellType,laserWeld.getProcessName());
            if(!result.isSuccess())
                throw new BussinessException(result.getMessage());
            ProcessFlowView processFlowView = result.getData();
            //获取工序
            ProcessInfo processInfo =  processInfoService.selectByProcessCode(laserWeld.getProcessName());
            if(processInfo == null)
                throw  new BussinessException(MessageFormat.format("工序{0}在系统不存在",laserWeld.getProcessName()));
            //laserWeld.setProcessId(processInfo.getId());
            laserWeld.setFlowVersion(processFlowView.getFlowVersion());
            laserWeld.setLineId(cellUploadView.getLineId());
            laserWeld.setCellType(cellType);
            laserWeld.setLotNo(cellUploadView.getLotNo());
            laserWeld.setWorkNo(cellUploadView.getOrderNo());
            //获取出入站时间、以及工序
            laserWeld.setId(BaseUtil.getLongId());
            laserWeld.saveInit();
            //更新电芯当前的工艺
            Integer cellState = laserWeld.getCellState();
            if(cellState==null || cellState==0)
                cellState = cellUploadView.getCellState();
            int i = 0;
            if(CellStateUtils.NG.equals(CellStateUtils.getCellStateFirst(cellState))){
                staticCellState = Constant.CellStates.NG.getValue();
                i = cellUploadMapper.updateProcStateByBarCode(null,laserWeld.getCellBarCode(),cellState,processInfo.getId(),laserWeld.getErrorCode(),laserWeld.getRemark());
            }
            else{
                i = cellUploadMapper.updateProcStateByBarCode(processFlowView.getProcessId(),laserWeld.getCellBarCode(),cellState,processInfo.getId(),laserWeld.getErrorCode(),laserWeld.getRemark());
            }
            if(i!=1)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
            if(CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellState))) {
                staticCellState = Constant.CellStates.OK.getValue();
            }
            i = laserWeldMapper.insert(laserWeld);
            if(i<=0)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);

            //统计效率
            if(staticCellState!=0){
                //查询是否存在
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date dateDay = laserWeld.getOutStation();
                if(dateDay==null)
                    dateDay = new Date();
                String day = dateFormat.format(dateDay);
                Long lineNo = cellUploadView.getLineId();
                String processCode = laserWeld.getProcessName();
                String deviceNo =laserWeld.getDeviceNo();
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