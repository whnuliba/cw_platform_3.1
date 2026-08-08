package com.chr.project.square.task.job.fms2mes.out;

import com.chr.common.Constant;
        import com.chr.common.MyObjectUtils;
        import com.chr.common.result.Result;
import com.chr.common.utils.DateTimeUtil;
import com.chr.common.utils.LogUtils;
        import com.chr.project.square.fms.dto.upload.UploadHeCheckProcessDto;
        import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.entity.ProcessFlow;
        import com.chr.project.square.task.job.fms2mes.DeviceDataToMesAbstract;
        import com.chr.project.square.tomes.common.MesConstant;
        import com.chr.project.square.tomes.pojo.Fms2MesHeCheckPo;
import com.chr.project.square.tomes.pojo.Fms2MesOCV1Outbound;

import java.util.ArrayList;
import java.util.List;

public class HeCheckOutDataToMesJob extends DeviceDataToMesAbstract<Fms2MesHeCheckPo> {
    @Override
    public String getPathCode() {
        return MesConstant.FMS2MESKey.HECHECK_OUT.getValue();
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
                    json = "{\"datas\":" + json + "}";
                    UploadHeCheckProcessDto heCheckResult = MyObjectUtils.deserialize(json.toString(),UploadHeCheckProcessDto.class);
                    if(heCheckResult == null)
                        return;
                    heCheckResult.datas.forEach(cc->
                    {
                        String cellBarCode =  cc.getCellBarCode();
                        if(cellBarCode==null || cellBarCode.length()==0)
                            return;
                        CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(cellBarCode);
                        //获取到工单号
                        String mfgOrderName=cellUploadView.getMfgOrderName();//Constant.ReTestState.NORMAL.getValue()
                        Integer reTest = Constant.ReTestState.NORMAL.getValue();
                        Result<ProcessFlow> result = processFlowService.findProcessFlowCellType(cellUploadView.getCellType(),reTest);
                        if(!result.isSuccess())
                            return;
                        ProcessFlow processFlow = result.getData();
                        String flowCode = processFlow.getFlowCode();//获取流程编码
                        Fms2MesHeCheckPo fms2MesHeCheckPo = new Fms2MesHeCheckPo();
                        fms2MesHeCheckPo.setMfgLineName(cellUploadView.getLineNo());
                        fms2MesHeCheckPo.setEquipmentName(cc.getDeviceNo());
                        fms2MesHeCheckPo.setSpecName(cc.getProcessName());
                        fms2MesHeCheckPo.setWorkflowName(flowCode);
                        fms2MesHeCheckPo.setWorkShift(cc.getWorkShift());
                        fms2MesHeCheckPo.setTrayName(null);
                        fms2MesHeCheckPo.setFactoryName("4210");
                        fms2MesHeCheckPo.setWorkOrder(mfgOrderName);
                        List<Fms2MesHeCheckPo.Container> containers = new ArrayList<>();
                        fms2MesHeCheckPo.setContainerNameList(containers);
                        Fms2MesHeCheckPo.Container container = new Fms2MesHeCheckPo.Container();
                        container.setContainerName(cc.getCellBarCode());
                        container.setLossReason(cc.getErrorCode());
                        container.setContainerLocation(null);
                        container.setHeLeakDetectRate(cc.getRackHeRate() ==null ?null:cc.getRackHeRate().toString());
                        //container.setHeResult(cc.getHeCheckVal());
                        container.setChamberPrevacAlarmSetting(cc.getVacuumAlarm() ==null ?null:cc.getVacuumAlarm().toString());
                        container.setChamberPrevacTest(cc.getActualVacuum() ==null ?null:cc.getActualVacuum().toString());
                        container.setChamberPrevacSettingTime(cc.getPreVacuumtime() ==null ?null:cc.getPreVacuumtime().toString());

                        container.setChamberVacAlarmSetting(cc.getCavityAlarm() ==null ?null:cc.getCavityAlarm().toString());
                        container.setChamberVacActualPressure(cc.getActCavityAlarm() ==null ?null:cc.getActCavityAlarm().toString());
                        container.setChamberVacTimeSetting(cc.getActVacuumtime() ==null ?null:cc.getActVacuumtime().toString());

                        container.setLeakagePressureSetting(cc.getLeakPress() ==null ?null:cc.getLeakPress().toString());
                        container.setLeakageTestPressure(cc.getCavityPressure() ==null ?null:cc.getCavityPressure().toUpperCase());
                        container.setHeDetectTimeSetting(cc.getDetectionTime() ==null ?null:cc.getDetectionTime().toString());
                        container.setHeDetectAlarmSetting(cc.getHeAlarm());

                        container.setHeDetectStation(null);

                        container.setStartTime(cc.getInStation() ==null ?null: DateTimeUtil.getFormatDate(cc.getInStation(),"yyyy-MM-dd HH:mm:ss"));
                        container.setEndTime(cc.getOutStation() ==null ?null: DateTimeUtil.getFormatDate(cc.getOutStation(),"yyyy-MM-dd HH:mm:ss"));
                        container.setSuccess(cc.getCellState() ==null ?null:cc.getCellState().toString());


                        containers.add(container);
                        sendData(c,fms2MesHeCheckPo,fms2mes.getData());
                    });

                }catch (Exception ex)
                {
                    LogUtils.getInstance(HeCheckOutDataToMesJob.class).error(ex.getMessage());
                }
            });
        }
    }
}
