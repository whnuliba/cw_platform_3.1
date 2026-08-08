package com.chr.project.square.task.job.fms2mes.out;

import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.dto.upload.UploadPointsForResultDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.task.entity.PointForResultReport;
import com.chr.project.square.task.job.fms2mes.DeviceDataToMesAbstract;
import com.chr.project.square.task.service.PointForResultReportService;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.pojo.Fms2MesPointsForResultPo;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ClassName ChargeOutDataToMesJob
 * Description 上传负分容数据到MES
 * Create by 王浩
 * Date 2021/9/23 19:30
 */
public class PointsForOutDataToMesJob extends DeviceDataToMesAbstract<Fms2MesPointsForResultPo> {
     @Autowired
    private PointForResultReportService pointForResultReportService;
    @Override
    public String getPathCode() {
        return MesConstant.FMS2MESKey.POINTS_OUT.getValue();
    }

    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {
        List<String> keys = getCacheKeys();
        if(keys!=null && keys.size()>0){
            keys.forEach(c->{
                try {
                    Result<FmsToMesInter> fms2mes = cancelPost(c,10);
                    if(fms2mes.isSuccess())
                        return;
                   Object json = redisClientService.get(c);
                   if(json==null)
                       return;
                   UploadPointsForResultDto uploadPointsForResultDto = MyObjectUtils.deserialize(json.toString(),UploadPointsForResultDto.class);
                   List<String> cellBarCodes =  uploadPointsForResultDto.getCells().stream().map(e->e.getCellBarCode()).collect(Collectors.toList());
                   if(cellBarCodes==null || cellBarCodes.size()==0)
                       return;
                    CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(cellBarCodes.get(0));
                    //获取到工单号
                    String mfgOrderName=cellUploadView.getMfgOrderName();//Constant.ReTestState.NORMAL.getValue()
                    Integer reTest = Constant.ReTestState.NORMAL.getValue();
                    Result<ProcessFlow> result = processFlowService.findProcessFlowCellType(cellUploadView.getCellType(),reTest);
                    if(!result.isSuccess())
                        return;
                    ProcessFlow processFlow = result.getData();
                    String flowCode = processFlow.getFlowCode();//获取流程编码
                    Fms2MesPointsForResultPo fms2MesPointsForResultPo = new Fms2MesPointsForResultPo();
                    fms2MesPointsForResultPo.setMfgLineName(cellUploadView.getLineNo());
                    fms2MesPointsForResultPo.setEquipmentName(uploadPointsForResultDto.getDeviceNo());
                    fms2MesPointsForResultPo.setSpecName(uploadPointsForResultDto.getProcessName());
                    fms2MesPointsForResultPo.setWorkflowName(flowCode);
                    fms2MesPointsForResultPo.setWorkShift(uploadPointsForResultDto.getWorkShift());
                    fms2MesPointsForResultPo.setTrayName(uploadPointsForResultDto.getPltCode());
                    fms2MesPointsForResultPo.setWorkOrder(mfgOrderName);
                    fms2MesPointsForResultPo.setFactoryName("4210");
                    List<Fms2MesPointsForResultPo.Cells> cells = new ArrayList<>();
                    fms2MesPointsForResultPo.setContainerNameList(cells);
                    uploadPointsForResultDto.getCells().forEach(cc->{
                        Fms2MesPointsForResultPo.Cells _cells = new Fms2MesPointsForResultPo.Cells();
                        _cells.setCapacity(cc.getTotalCapacity());
                        _cells.setContainerName(cc.getCellBarCode());
                        _cells.setLossReason(cc.getErrorCode());
                        _cells.setContainerLocation(cc.getChannelNo() == null? null:cc.getChannelNo().toString());
                        _cells.setTemperature(cc.getTemperature());
                        _cells.setHumidity(null);
                        _cells.setAirCleanliness(null);
                        _cells.setSuccess(cc.getCellState());
                        _cells.setProcessMark(cc.getCellState());
                        _cells.setStartTime(cc.getBeginTime());
                        _cells.setEndTime(cc.getEndTime());
                        _cells.setDcCapacity(cc.getTotalCapacity() == null? null:cc.getTotalCapacity().toString());
                        _cells.setStartVoltage(cc.getBeginVoltage() == null? null:cc.getBeginVoltage().toString());
                        _cells.setVoltageSelect(null);
                        cells.add(_cells);
                        List<Fms2MesPointsForResultPo.CellDts> cellDts = new ArrayList<>();
                        _cells.setFormationDataList(cellDts);
                        cc.getResults().forEach(d->{
                            Fms2MesPointsForResultPo.CellDts _cellDts=new Fms2MesPointsForResultPo.CellDts();
                            _cellDts.setSettingStepName(d.getSettingStepName());
                            _cellDts.setSettingTime(d.getSettingTime());
                            _cellDts.setSettingCurrent(d.getSettingCurrent());
                            _cellDts.setSettingVoltage(d.getSettingVoltage());
                            _cellDts.setSettingEndCurrent(d.getSettingEndCurrent());
                            _cellDts.setSettingCycleFrequency(d.getSettingCycleFrequency());
                            _cellDts.setSettingStartStepName(d.getSettingStartStepName());
                            _cellDts.setSettingEndStepName(d.getSettingEndStepName());
                            //modified by muwm 2021-11-25 将序号和flowCode 给到MES实际工序名称
                            _cellDts.setActualStepName(d.getSequence() ==null? d.getFlowCode():d.getSequence().toString() + ":" + d.getFlowCode());
                            //_cellDts.setActualStepName(d.getActualStepName());
                            //modified by muwm 2021-11-25
                            _cellDts.setActualTime(d.getActualTime());
                            _cellDts.setActualCurrent(d.getActualCurrent());
                            _cellDts.setActualVoltage(d.getActualVoltage());
                            _cellDts.setActualEndCurrent(d.getActualEndCurrent());
                            _cellDts.setActualCycleFrequency(d.getActualCycleFrequency());
                            _cellDts.setActualStartStepName(d.getActualStartStepName());
                            _cellDts.setActualEndStepName(d.getActualEndStepName());
                            _cellDts.setStepStartCapacity(d.getStartCapacity());
                            _cellDts.setStepEndCapacity(d.getStopCapacity());
                            _cellDts.setStepStartVoltage(d.getStartVoltage());
                            _cellDts.setStepEndVoltage(d.getStopVoltage());
                            _cellDts.setStepStartCurrent(d.getStartCurrent());
                            _cellDts.setStepEndCurrent(d.getStopCurrent());
                            _cellDts.setStepStartEnergy(d.getStartEnergy());
                            _cellDts.setStepEndEnergy(d.getStopEnergy());
                            _cellDts.setContainerName(cc.getCellBarCode());
                            cellDts.add(_cellDts);
                        });
                    });
                    sendData(c,fms2MesPointsForResultPo,fms2mes.getData());
                    pointForResultReportService.batchSave(copyReport(uploadPointsForResultDto));
                }catch (Exception ex){
                    LogUtils.getInstance(PointsForOutDataToMesJob.class).error(ex.getMessage());
                }
            });
        }
        //获取值

    }

    private List<PointForResultReport> copyReport(UploadPointsForResultDto device) {
        CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(device.getCells().get(0).getCellBarCode());
        String cellType = device.getCellType();
        if (cellUploadView == null) {
            ResponseEntity.error("电池信息为空！不存在FMS系统中、电芯条码为：" + device.getCells().get(0).getCellBarCode());
        }
        if (!StringUtil.isNoneEmpty(device.getCellType())) {
            cellType = cellUploadView.getCellType();
            device.setCellType(cellType);
        }
        Result<ProcessFlow> flowResult = processFlowService.findProcessFlowCellType(cellType, Constant.ReTestState.NORMAL.getValue());
        if (!flowResult.isSuccess())
            throw new BussinessException(MessageFormat.format("当前系统未找到指定的工序{0}", device.getProcessName()));
        ProcessFlow processFlow = flowResult.getData();
        List<PointForResultReport> list = new ArrayList<>();
        for (UploadPointsForResultDto.SubPointsForResultDto dto : device.getCells()) {
            PointForResultReport hed = new PointForResultReport();
            String id = BaseUtil.getUUID();
            hed.setId(id);
            hed.setTemperature(dto.getTemperature());
            hed.setBeginTime(dto.getBeginTime());
            hed.setEndTime(dto.getEndTime());
            hed.setBeginVoltage(dto.getBeginVoltage());
            hed.setEndVoltage(dto.getEndVoltage());
            hed.setCellBarCode(dto.getCellBarCode());
            hed.setCellState(dto.getCellState());
            hed.setChannelNo(dto.getChannelNo());
            hed.setCreateTime(new Date());
            String retest = dto.getRetest()==null?""+ Constant.ReTestState.NORMAL.getValue(): dto.getRetest()+"";
            hed.setFlowCode(retest);
            hed.setTotalCapacity(dto.getTotalCapacity());
            hed.setBoxCode(device.getBoxCode());
            hed.setCellType(cellType);
            hed.setProcessName(device.getProcessName());
            hed.setDeviceNo(device.getDeviceNo());
            hed.setInStation(device.getInStation());
            hed.setOutStation(device.getOutStation());
            hed.setPltCode(device.getPltCode());
            hed.setLotNo(cellUploadView.getLotNo());
            hed.setWorkNo(cellUploadView.getOrderNo());
            hed.setLineId(cellUploadView.getLineId());
            hed.setProtectCode(device.getProtectCode());
            hed.setWorkPeople(device.getWorkPeople());
            hed.setWorkShift(device.getWorkShift());
            hed.setVacuum(device.getVacuum());
            hed.setFlowVersion(processFlow.getFlowVersion());
            hed.setStatus(MyConstant.DeviceDataState.NEW.getValue());
            //cellBarCodes.add(dto.getCellBarCode());
            // dto.getResults()
            //Field [] fields = hed.getClass().getFields();
            for (PointsForResultDts c : dto.getResults()) {
                int step = c.getSequence();
                try {
                    Field stepT = hed.getClass().getDeclaredField("stepT" + step);
                    stepT.setAccessible(true);
                    stepT.set(hed, c.getTemperature());
                    Field stepVA = hed.getClass().getDeclaredField("stepVa" + step);
                    stepVA.setAccessible(true);
                    stepVA.set(hed, c.getVacuum());
                    Field stepVB1 = hed.getClass().getDeclaredField("stepVB" + step);
                    stepVB1.setAccessible(true);
                    stepVB1.set(hed,c.getStartVoltage());
                    Field stepVE1 = hed.getClass().getDeclaredField("stepVE" + step);
                    stepVE1.setAccessible(true);
                    stepVE1.set(hed,c.getStopVoltage());
                    Field stepCapB1 = hed.getClass().getDeclaredField("stepCapB" + step);
                    stepCapB1.setAccessible(true);
                    stepCapB1.set(hed,c.getStartCapacity());
                    Field stepCapE1 = hed.getClass().getDeclaredField("stepCapE" + step);
                    stepCapE1.setAccessible(true);
                    stepCapE1.set(hed,c.getStopCapacity());
                    Field stepCurB1 = hed.getClass().getDeclaredField("stepCurB" + step);
                    stepCurB1.setAccessible(true);
                    stepCurB1.set(hed,c.getStartCurrent());
                    Field stepCurE1 = hed.getClass().getDeclaredField("stepCurE" + step);
                    stepCurE1.setAccessible(true);
                    stepCurE1.set(hed,c.getStopCurrent());
                    Field stepEneB1 = hed.getClass().getDeclaredField("stepEneB" + step);
                    stepEneB1.setAccessible(true);
                    stepEneB1.set(hed,c.getStartEnergy());
                    Field stepEneE1 = hed.getClass().getDeclaredField("stepEneE" + step);
                    stepEneE1.setAccessible(true);
                    stepEneE1.set(hed,c.getStopCapacity());
                    //时间计算
                    Date start =  c.getStartTime();
                    Date stop = c.getStopTime();
                    if(start!=null ||stop!=null ){
                        long startTime = start.getTime();
                        long stopTime = stop.getTime();
                        long sleep =  (stopTime-startTime)/(60*1000);
                        BigDecimal decimal = BigDecimal.valueOf(sleep);
                        Field stepTime = hed.getClass().getDeclaredField("stepTime" + step);
                        stepTime.setAccessible(true);
                        stepTime.set(hed,decimal);
                    }
                } catch (NoSuchFieldException e) {
                    e.printStackTrace();
                    LogUtils.getInstance(this.getClass()).error(e.getMessage());
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                    LogUtils.getInstance(this.getClass()).error(e.getMessage());
                }
            }
            list.add(hed);
        }
        return list;
    }
}
