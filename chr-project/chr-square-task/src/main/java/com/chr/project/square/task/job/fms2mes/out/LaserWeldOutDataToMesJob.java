package com.chr.project.square.task.job.fms2mes.out;

import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.result.Result;
import com.chr.common.utils.DateTimeUtil;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.dto.upload.UploadLaserWeldResultDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.task.job.fms2mes.DeviceDataToMesAbstract;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.pojo.Fms2MesHeCheckPo;
import com.chr.project.square.tomes.pojo.Fms2MesLaserWeldPo;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class LaserWeldOutDataToMesJob extends DeviceDataToMesAbstract<Fms2MesLaserWeldPo> {
    @Override
    public String getPathCode() {
        return MesConstant.FMS2MESKey.LASERWELD_OUT.getValue();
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
                    UploadLaserWeldResultDto laserWeldResult = MyObjectUtils.deserialize(json.toString(),UploadLaserWeldResultDto.class);
                    if(laserWeldResult ==null)
                        return;
                    laserWeldResult.datas.forEach(cc->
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
                        Fms2MesLaserWeldPo fms2MesLaserWeldPo = new Fms2MesLaserWeldPo();
                        fms2MesLaserWeldPo.setMfgLineName(cellUploadView.getLineNo());
                        fms2MesLaserWeldPo.setEquipmentName(cc.getDeviceNo());
                        fms2MesLaserWeldPo.setSpecName(cc.getProcessName());
                        fms2MesLaserWeldPo.setWorkflowName(flowCode);
                        fms2MesLaserWeldPo.setWorkShift(cc.getWorkShift());
                        fms2MesLaserWeldPo.setTrayName(null);
                        fms2MesLaserWeldPo.setFactoryName("4210");
                        fms2MesLaserWeldPo.setWorkOrder(mfgOrderName);
                        List<Fms2MesLaserWeldPo.Container> containers = new ArrayList<>();
                        fms2MesLaserWeldPo.setContainerNameList(containers);
                        Fms2MesLaserWeldPo.Container container = new Fms2MesLaserWeldPo.Container();

                        container.setUpNailOffset(cc.getOffsetTop() ==null?null:cc.getOffsetTop().toString());
                        container.setWeldingOffset(cc.getWeldOffset() ==null?null:cc.getWeldOffset().toString());
                        container.setPressurizedTensileStrength(null);
                        container.setMaxFusionDepth(cc.getMaxPenetration() ==null?null:cc.getMaxPenetration().toString());
                        container.setMaxFusionWidth(cc.getMaxWidth() ==null?null:cc.getMaxWidth().toString());
                        container.setEffectiveFusionDepth(cc.getEffectivePenetration() ==null?null:cc.getEffectivePenetration().toString());
                        container.setWeldingStation(cc.getWeldStation());
                        container.setNailContainer(null);
                        container.setCpContainer(cc.getBnNo());
                        container.setStartTime(cc.getInStation() ==null?null:DateTimeUtil.getFormatDate(cc.getInStation(),"yyyy-MM-dd HH:mm:ss"));
                        container.setHumidity(null);
                        container.setTemperature(null);
                        container.setAirCleanliness(null);
                        container.setTopCover(null);
                        container.setJigName(null);
                        container.setCleanCcdResult(null);

                        container.setEndTime(cc.getOutStation() == null? null:DateTimeUtil.getFormatDate(cc.getOutStation(),"yyyy-MM-dd HH:mm:ss"));
                        container.setWeldingAfterCcdResult(null);
                        container.setLaserCleanPower(cc.getLcFrequency() == null? null:cc.getLcFrequency().toString());
                        container.setLaserCleanSpeed(cc.getLcSpeed() == null? null:cc.getLcSpeed().toString());
                        container.setLaserCleanZPosition(cc.getLaserZAway() == null? null:cc.getLaserZAway().toString());
                        container.setLaserCleanDePower(cc.getLaserDefocus() ==null?null:cc.getLaserDefocus().toString());
                        container.setLaserPreweldGasFlow(cc.getLaserProtFlow() ==null?null:cc.getLaserProtFlow().toString());
                        container.setProtectAirPressure(cc.getProtectPress() ==null?null:cc.getProtectPress().toString());
                        container.setLaserPreweldPower(cc.getLaserPower() ==null?null:cc.getLaserPower().toString());
                        container.setLaserPreweldSpeed(cc.getWeldSpeed() ==null?null:cc.getWeldSpeed().toString());
                        container.setLaserPreweldFrequency(cc.getFrequency() ==null?null:cc.getFrequency().toString());
                        container.setLaserPreweldPulseWidth(cc.getPulseWidth() ==null?null:cc.getPulseWidth().toString());
                        container.setLaserPreweldDePower(cc.getDefocus() ==null?null:cc.getDefocus().toString());
                        container.setLaserPreweldProtectAirFlow(cc.getProtFlow() ==null?null:cc.getProtFlow().toString());
                        container.setLaserFullWelPower(cc.getLaserFullPower() ==null?null:cc.getLaserFullPower().toString());
                        container.setLaserPreweldSpeed(cc.getLaserFullSpeed() ==null?null:cc.getLaserFullSpeed().toString());
                        container.setLaserFullWelPulseWidth(cc.getLaserFullPulseWidth() ==null?null:cc.getLaserFullPulseWidth().toString());
                        container.setProtectPressure(null);
                        container.setDustWindSpeed(cc.getDustWindSpeed() ==null?null:cc.getDustWindSpeed().toString());
                        container.setWeldCcdResult(cc.getWeldCcdResult());
                        container.setSuccess(cc.getCellState() ==null?null:cc.getCellState().toString());
                        container.setNailResult(cc.getNailResult());
                        container.setLossReason(cc.getErrorCode());
                        container.setLaserFullWelSpeed(cc.getLaserFullSpeed() ==null?null:cc.getLaserFullSpeed().toString());
                        container.setContainerLocation(null);
                        container.setContainerName(cc.getCellBarCode());
                        containers.add(container);
                        sendData(c,fms2MesLaserWeldPo,fms2mes.getData());
                    });

                }catch (Exception ex)
                {
                    LogUtils.getInstance(LaserWeldOutDataToMesJob.class).error(ex.getMessage());
                }
            });
        }
    }
}
