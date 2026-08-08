package com.chr.project.square.task.job.fms2mes.out;

import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.result.Result;
import com.chr.common.utils.DateTimeUtil;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.dto.upload.UploadOCV1ResultDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.task.job.fms2mes.DeviceDataToMesAbstract;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.pojo.Fms2MesOCV1Outbound;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OCV1OutDataToMesJob extends DeviceDataToMesAbstract<Fms2MesOCV1Outbound> {
    @Override
    public String getPathCode() {
        return MesConstant.FMS2MESKey.OCV1_OUT.getValue();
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

                    UploadOCV1ResultDto ocv1ResultDto = MyObjectUtils.deserialize(json.toString(),UploadOCV1ResultDto.class);
                    List<String> cellBarCodes =  ocv1ResultDto.getCells().stream().map(e->e.getCellBarCode()).collect(Collectors.toList());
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
                    Fms2MesOCV1Outbound fms2MesOCV1Outbound = new Fms2MesOCV1Outbound();
                    fms2MesOCV1Outbound.setMfgLineName(cellUploadView.getLineNo());
                    fms2MesOCV1Outbound.setEquipmentName(ocv1ResultDto.getDeviceNo());
                    fms2MesOCV1Outbound.setSpecName(ocv1ResultDto.getProcessName());
                    fms2MesOCV1Outbound.setWorkflowName(flowCode);
                    fms2MesOCV1Outbound.setWorkShift(ocv1ResultDto.getWorkShift());
                    fms2MesOCV1Outbound.setTrayName(ocv1ResultDto.getPltCode());
                    fms2MesOCV1Outbound.setWorkOrder(mfgOrderName);
                    fms2MesOCV1Outbound.setFactoryName("4210");
                    fms2MesOCV1Outbound.setTrayStartTime(ocv1ResultDto.getInStation() == null?null:ocv1ResultDto.getInStation().toString());
                    fms2MesOCV1Outbound.setTrayEndTime(ocv1ResultDto.getOutStation() == null?null:ocv1ResultDto.getOutStation().toString());
                    List<Fms2MesOCV1Outbound.Container> containers = new ArrayList<>();
                    fms2MesOCV1Outbound.setContainerNameList(containers);
                    ocv1ResultDto.getCells().forEach(cc ->
                    {
                        Fms2MesOCV1Outbound.Container container = new Fms2MesOCV1Outbound.Container();
                        container.setContainerName(cc.getCellBarCode());
                        container.setContainerLocation(cc.getChannelNo() == null?null:cc.getChannelNo().toString());
                        container.setImp1(cc.getIMP() == null?null:cc.getIMP().toString());
                        container.setOcv1(cc.getOCV() == null?null:cc.getOCV().toString());
                        container.setLossReason(cc.getErrorCode());
                        container.setSuccess(cc.getCellState() ==null ?null:cc.getCellState().toString());
                        container.setStartTime(ocv1ResultDto.getInStation() ==null ?null: DateTimeUtil.getFormatDate(ocv1ResultDto.getInStation(),"yyyy-MM-dd HH:mm:ss"));
                        container.setEndTime(ocv1ResultDto.getOutStation() ==null ?null: DateTimeUtil.getFormatDate(ocv1ResultDto.getOutStation(),"yyyy-MM-dd HH:mm:ss"));
                        containers.add(container);
                    });
                    sendData(c,fms2MesOCV1Outbound,fms2mes.getData());
                }catch (Exception ex)
                {
                    LogUtils.getInstance(OCV1OutDataToMesJob.class).error(ex.getMessage());
                }
            });
            }
        }
}
