package com.chr.project.square.task.job.fms2mes.out;

import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.result.Result;
import com.chr.common.utils.DateTimeUtil;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.dto.upload.UploadDCIRResultDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.task.job.fms2mes.DeviceDataToMesAbstract;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.pojo.Fms2MesDCIROutboundPo;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DCIROutDataToMesJob extends DeviceDataToMesAbstract<Fms2MesDCIROutboundPo> {
    @Override
    public String getPathCode() {
        return MesConstant.FMS2MESKey.DCIR_OUT.getValue();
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
                    UploadDCIRResultDto dcirResultDto = MyObjectUtils.deserialize(json.toString(),UploadDCIRResultDto.class);
                    List<String> cellBarCodes =  dcirResultDto.getCells().stream().map(e->e.getCellBarCode()).collect(Collectors.toList());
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
                    Fms2MesDCIROutboundPo fms2MesDCIROutboundPo = new Fms2MesDCIROutboundPo();
                    fms2MesDCIROutboundPo.setMfgLineName(cellUploadView.getLineNo());
                    fms2MesDCIROutboundPo.setEquipmentName(dcirResultDto.getDeviceNo());
                    fms2MesDCIROutboundPo.setSpecName(dcirResultDto.getProcessName());
                    fms2MesDCIROutboundPo.setWorkflowName(flowCode);
                    fms2MesDCIROutboundPo.setWorkShift(dcirResultDto.getWorkShift());
                    fms2MesDCIROutboundPo.setTrayName(dcirResultDto.getPltCode());
                    fms2MesDCIROutboundPo.setWorkOrder(mfgOrderName);
                    fms2MesDCIROutboundPo.setFactoryName("4210");

                    List<Fms2MesDCIROutboundPo.Container> containers = new ArrayList<>();
                    fms2MesDCIROutboundPo.setContainerNameList(containers);
                    dcirResultDto.getCells().forEach(cc ->
                    {
                        Fms2MesDCIROutboundPo.Container container = new Fms2MesDCIROutboundPo.Container();
                        container.setContainerName(cc.getCellBarCode());
                        container.setContainerLocation(cc.getChannelNo() ==null? null:cc.getChannelNo().toString());
                        container.setDcirValue(cc.getDCIR() ==null? null:cc.getDCIR().toString());
                        container.setStartingVoltage(cc.getOCV() ==null? null:cc.getOCV().toString());
                        container.setTestCurrent(cc.getTestI() ==null? null:cc.getTestI().toString());
                        container.setTestTime(cc.getTestTime() ==null? null:cc.getTestTime().toString());
                        container.setSuccess(cc.getCellState() ==null ?null:cc.getCellState().toString());
                        container.setLossReason(cc.getErrorCode());
                        container.setStartTime(dcirResultDto.getInStation() ==null ?null: DateTimeUtil.getFormatDate(dcirResultDto.getInStation(),"yyyy-MM-dd HH:mm:ss"));
                        container.setEndTime(dcirResultDto.getOutStation() ==null ?null: DateTimeUtil.getFormatDate(dcirResultDto.getOutStation(),"yyyy-MM-dd HH:mm:ss"));
                        containers.add(container);
                    });
                    sendData(c,fms2MesDCIROutboundPo,fms2mes.getData());
                }catch (Exception ex)
                {
                    LogUtils.getInstance(DCIROutDataToMesJob.class).error(ex.getMessage());
                }
            });
        }
    }
}
