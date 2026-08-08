package com.chr.project.square.task.job.fms2mes.out;

import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.result.Result;
import com.chr.common.utils.DateTimeUtil;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.dto.upload.UploadCoatingResultDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.task.job.fms2mes.DeviceDataToMesAbstract;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.pojo.Fms2MesCoatingPo;
import com.chr.project.square.tomes.pojo.Fms2MesHeCheckPo;
import com.chr.project.square.tomes.pojo.Fms2MesOCV1Outbound;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CoatingOutDataToMesJob  extends DeviceDataToMesAbstract<Fms2MesCoatingPo> {
    @Override
    public String getPathCode() {
        return MesConstant.FMS2MESKey.COATINT_OUT.getValue();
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
                    UploadCoatingResultDto coatingResult = MyObjectUtils.deserialize(json.toString(),UploadCoatingResultDto.class);
                    if(coatingResult == null)
                        return;
                    coatingResult.datas.forEach(cc->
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

                        Fms2MesCoatingPo fms2MesCoatingPo = new Fms2MesCoatingPo();
                        fms2MesCoatingPo.setMfgLineName(cellUploadView.getLineNo());
                        fms2MesCoatingPo.setEquipmentName(cc.getDeviceNo());
                        fms2MesCoatingPo.setSpecName(cc.getProcessName());
                        fms2MesCoatingPo.setWorkflowName(flowCode);
                        fms2MesCoatingPo.setWorkShift(cc.getWorkShift());
                        fms2MesCoatingPo.setTrayName(null);
                        fms2MesCoatingPo.setWorkOrder(mfgOrderName);
                        fms2MesCoatingPo.setFactoryName("4210");

                        List<Fms2MesCoatingPo.Container> containers = new ArrayList<>();
                        fms2MesCoatingPo.setContainerNameList(containers);
                        Fms2MesCoatingPo.Container container = new Fms2MesCoatingPo.Container();
                        container.setContainerName(cc.getCellBarCode());
                        container.setContainerLocation(null);
                        container.setBottomWidth(cc.getBtmBlueWidth() == null?null:cc.getBtmBlueWidth().toString());
                        container.setSideWidth(cc.getSideBlueWidth() == null?null:cc.getSideBlueWidth().toString());
                        container.setTopOffLength(cc.getTopOffset() == null?null:cc.getTopOffset().toString());
                        container.setFlatness(cc.getFlatness() == null?null:cc.getFlatness().toString());
                        container.setAnodeElectrodeHeight(cc.getHeight1() == null?null:cc.getHeight1().toString());
                        container.setCathodeElectrodeHeight(cc.getHeight2() == null?null:cc.getHeight2().toString());
                        container.setAnodeShoulderHeight(cc.getHeight3() == null?null:cc.getHeight3().toString());
                        container.setCathodeShoulderHeight(cc.getHeight4() == null?null:cc.getHeight4().toString());
                        container.setWidth(cc.getWidth1() == null?null:cc.getWidth1().toString());
                        container.setThickness(cc.getThick() == null?null:cc.getThick().toString());

                        container.setStartTime(cc.getInStation() == null?null: DateTimeUtil.getFormatDate(cc.getInStation(),"yyyy-MM-dd HH:mm:ss"));
                        container.setEndTime(cc.getOutStation() == null?null: DateTimeUtil.getFormatDate(cc.getOutStation(),"yyyy-MM-dd HH:mm:ss"));
                        container.setDimensionPressure(cc.getSizePress() == null?null:cc.getSizePress().toString());
                        container.setInsulationPressure(cc.getInsulationPress() == null?null:cc.getInsulationPress().toString());
                        container.setTestVoltage(cc.getVoltage());
                        container.setLeakageCurrent(cc.getCurrent());
                        container.setTimeDualTest(cc.getTestTime() == null?null:cc.getTestTime().toString());
                        container.setTestDimesionResult(cc.getSizeResult() == null?null:cc.getSizeResult().toString());
                        container.setTestInsulationResult(cc.getInsulationResult() == null?null:cc.getInsulationResult().toString());
                        container.setTestWeightResult(cc.getWeightResult() == null?null:cc.getWeightResult().toString());
                        container.setContainerWeight(cc.getWeight() == null?null:cc.getWeight().toString());
                        container.setSuccess(cc.getCellState() ==null ?null:cc.getCellState().toString());
                        container.setLossReason(cc.getErrorCode());
                        containers.add(container);
                        sendData(c,fms2MesCoatingPo,fms2mes.getData());
                    });

                }catch (Exception ex)
                {
                    LogUtils.getInstance(CoatingOutDataToMesJob.class).error(ex.getMessage());
                }
            });
            }
        }
}
