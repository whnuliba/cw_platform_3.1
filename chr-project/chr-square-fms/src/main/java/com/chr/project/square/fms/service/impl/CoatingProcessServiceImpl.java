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
import com.chr.project.square.fms.dto.CoatingProcessDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.CellFlowMappingMapper;
import com.chr.project.square.fms.mapper.CellUploadMapper;
import com.chr.project.square.fms.mapper.CoatingProcessMapper;
import com.chr.project.square.fms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CoatingProcessServiceImpl extends BaseLongServiceImpl<CoatingProcessMapper, CoatingProcess> implements CoatingProcessService {

    @Autowired
    private CoatingProcessMapper coatingProcessMapperMapper;
    @Override
    protected CoatingProcessMapper mapper() {
        return coatingProcessMapperMapper;
    }
    @Autowired
    private CellUploadMapper cellUploadMapper;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Autowired
    private DataMigrationBarCodeService dataMigrationBarCodeService;
    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;
    @Autowired
    private CellCompleteProductOrderService cellCompleteProductOrderService;
    @Autowired
    private FmsSubmitWorkToSapService fmsSubmitWorkToSapService;
    @Override
    protected CoatingProcess defaultModel() {
        return new CoatingProcess();
    }

    @Override
    public Page<CoatingProcess> getCoatingProcess(Page<CoatingProcessDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new CoatingProcessDto());
        List<CoatingProcess> lst =mapper().getCoatingProcess(page);
        int count = mapper().getCoatingProcessTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int batchSave(List<CoatingProcess> coatingProcesss) {
        if(coatingProcesss==null || coatingProcesss.size()==0)
            throw new BussinessException("包膜上传接口数据为空，请检查");
        List<String> cellBarCodes = coatingProcesss.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        if(cellBarCodes==null || cellBarCodes.size()==0)
            throw  new BussinessException("没有找到电芯数据");
        int count=coatingProcessMapperMapper.selectCountByCellBarCodes(cellBarCodes);
        int retest = Constant.ReTestState.NORMAL.getValue();
        if(count>0){
            retest=Constant.ReTestState.RETEST.getValue();
            coatingProcesss.forEach(c->c.setRetest(Constant.ReTestState.RETEST.getValue()));
            coatingProcessMapperMapper.updateStatusByCellBarCodes(MyConstant.DeviceDataState.OLD.getValue(),cellBarCodes);
        }
        List<CellUploadView> list = new ArrayList<>();
        for (CoatingProcess coatingProcess :coatingProcesss){

            //查询电芯

            CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(coatingProcess.getCellBarCode());
            if(cellUploadView==null)
                throw  new BussinessException(MessageFormat.format("当前电芯{0}在系统不存在",coatingProcess.getCellBarCode()));
            if(!StringUtil.isNoneEmpty(coatingProcess.getProcessName()))
                throw  new BussinessException(MessageFormat.format("当前电芯{0}工序名称（processName）为空",coatingProcess.getCellBarCode()));
            //获取电芯型号
            //判断工序是否相同
            if(!coatingProcess.getProcessName().equals(cellUploadView.getProcessCode()))
                throw new BussinessException(MessageFormat.format("工序异常当前系统记录的工序是{0},包膜上报的工序{1}",cellUploadView.getProcessCode(),coatingProcess.getProcessName()));
            String cellType = cellUploadView.getCellType();
            Result<ProcessFlowView> result = processFlowService.getNextProcess(cellType,coatingProcess.getProcessName());
            if(!result.isSuccess())
                throw new BussinessException(result.getMessage());
            ProcessFlowView processFlowView = result.getData();
            //获取工序
            ProcessInfo processInfo =  processInfoService.selectByProcessCode(coatingProcess.getProcessName());
            if(processInfo == null)
                throw  new BussinessException(MessageFormat.format("工序{0}在系统不存在",processInfo.getProcessName()));
            coatingProcess.setProcessId(processInfo.getId());
            coatingProcess.setFlowVersion(processFlowView.getFlowVersion());
            coatingProcess.setLineId(cellUploadView.getLineId());
            coatingProcess.setCellType(cellType);
            coatingProcess.setLotNo(cellUploadView.getLotNo());
            coatingProcess.setWorkNo(cellUploadView.getOrderNo());
            //获取出入站时间、以及工序
            coatingProcess.setId(BaseUtil.getLongId());
            coatingProcess.saveInit();
            //更新电芯当前的工艺
            Integer cellState = coatingProcess.getCellState();
            if(cellState==null || cellState==0)
                cellState = cellUploadView.getCellState();
            int i = 0;
            int staticCellState = 0;
            if(CellStateUtils.NG.equals(CellStateUtils.getCellStateFirst(cellState))) {
                staticCellState = Constant.CellStates.NG.getValue();
                i = cellUploadMapper.updateProcStateByBarCode(null, coatingProcess.getCellBarCode(), cellState, coatingProcess.getProcessId(), coatingProcess.getErrorCode(), coatingProcess.getRemark());
            }
            else
                i = cellUploadMapper.updateProcStateByBarCode(processFlowView.getProcessId(),coatingProcess.getCellBarCode(),cellState,coatingProcess.getProcessId(),coatingProcess.getErrorCode(),coatingProcess.getRemark());
            if(i!=1)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
            //更新电芯状态为下线状态
            i=cellUploadMapper.updateSubLineStateByCellBarCode(coatingProcess.getCellBarCode(), Constant.LineStates.OFFLINE.getValue(),null);
            if(i<=0)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
            i = coatingProcessMapperMapper.insert(coatingProcess);
            if(i<=0)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
            if(CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellState))){
                list.add(cellUploadView);
                staticCellState = Constant.CellStates.OK.getValue();
                //需要记录被迁移的数据到迁移表
                DataMigrationBarCode dataMigrationBarCode = new DataMigrationBarCode();
                dataMigrationBarCode.setCellBarCode(coatingProcess.getCellBarCode());
                dataMigrationBarCode.setStatus(MyConstant.DataProcStates.UNFINISHED.getValue());
                dataMigrationBarCode.setCreateTime(cellUploadView.getCreateTime());
                dataMigrationBarCode.setOfflineTime(coatingProcess.getOutStation());
                dataMigrationBarCodeService.replaceSave(dataMigrationBarCode);
            }
            //统计效率
            if(staticCellState!=0){
                //查询是否存在
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date dateDay = coatingProcess.getOutStation();
                if(dateDay==null)
                    dateDay = new Date();
                String day = dateFormat.format(dateDay);
                Long lineNo = cellUploadView.getLineId();
                String processCode = coatingProcess.getProcessName();
                String deviceNo =coatingProcess.getDeviceNo();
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
        //处理报工
        if(list.size()<=0)
            return 1;
        List<String> cellCodes = list.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        Map<String,CellUploadView> cellUploadViewMap = list.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode, c->c));
        List<CellCompleteProductOrder> orders = cellCompleteProductOrderService.selectLineAndOrderByCellList(cellCodes);
        if(orders==null || orders.size()<=0)
            return 1;
        List<FmsSubmitWorkToSap> fmsSubmitWorkToSaps = new ArrayList<>();
        for(CellCompleteProductOrder o :orders){
            if(!cellUploadViewMap.containsKey(o.getCellBarCode()))
                continue;
            FmsSubmitWorkToSap fmsSubmitWorkToSap = new FmsSubmitWorkToSap();
            fmsSubmitWorkToSap.setCellBarCode(o.getCellBarCode());
            fmsSubmitWorkToSap.setLineNo(o.getLineNo());
            fmsSubmitWorkToSap.setLotNo(cellUploadViewMap.get(o.getCellBarCode()).getLotNo());
            fmsSubmitWorkToSap.setOrderNo(o.getSapNo());
            fmsSubmitWorkToSap.setSubState(MyConstant.FmsToMesStates.WAIT.getValue());
            fmsSubmitWorkToSap.setProcessCode(cellUploadViewMap.get(o.getCellBarCode()).getProcessCode());
            fmsSubmitWorkToSap.setWipSpace(coatingProcesss.get(0).getDeviceNo());
            fmsSubmitWorkToSap.setWorkHour1(BigDecimal.valueOf(24));
            fmsSubmitWorkToSap.setUnit("PCS");
            fmsSubmitWorkToSap.setRackCode(o.getRackCode());
            fmsSubmitWorkToSap.setMoveType("261");
            fmsSubmitWorkToSap.setWorkSpace("4210");
            fmsSubmitWorkToSap.setCreateTime(o.getOutTime());
            fmsSubmitWorkToSap.setId(BaseUtil.getLongId());
            fmsSubmitWorkToSap.setCreateUser("包膜");
            fmsSubmitWorkToSap.setStatus(MyConstant.DistributionState.NORMAL.getValue());
            fmsSubmitWorkToSap.setCellState(Constant.CellStates.OK.getValue());
            fmsSubmitWorkToSaps.add(fmsSubmitWorkToSap);
        }
        fmsSubmitWorkToSapService.insertBatch(fmsSubmitWorkToSaps);
        cellCompleteProductOrderService.deleteByCellList(cellCodes);
        return 1;
    }
}
