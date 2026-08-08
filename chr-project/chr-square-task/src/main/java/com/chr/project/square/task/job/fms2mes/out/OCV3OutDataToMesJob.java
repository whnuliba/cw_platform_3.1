package com.chr.project.square.task.job.fms2mes.out;

import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.result.Result;
import com.chr.common.utils.DateTimeUtil;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.dto.upload.UploadOCV3ResultDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.task.job.fms2mes.DeviceDataToMesAbstract;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.pojo.Fms2MesOCV3Outbound;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OCV3OutDataToMesJob extends DeviceDataToMesAbstract<Fms2MesOCV3Outbound> {
    @Override
    public String getPathCode() {
        return MesConstant.FMS2MESKey.OCV3_OUT.getValue();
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
                    UploadOCV3ResultDto ocv3ResultDto = MyObjectUtils.deserialize(json.toString(),UploadOCV3ResultDto.class);
                    List<String> cellBarCodes =  ocv3ResultDto.getCells().stream().map(e->e.getCellBarCode()).collect(Collectors.toList());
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
                    Fms2MesOCV3Outbound fms2MesOCV3Outbound = new Fms2MesOCV3Outbound();
                    fms2MesOCV3Outbound.setMfgLineName(cellUploadView.getLineNo());
                    fms2MesOCV3Outbound.setEquipmentName(ocv3ResultDto.getDeviceNo());
                    fms2MesOCV3Outbound.setSpecName(ocv3ResultDto.getProcessName());
                    fms2MesOCV3Outbound.setWorkflowName(flowCode);
                    fms2MesOCV3Outbound.setWorkShift(ocv3ResultDto.getWorkShift());
                    fms2MesOCV3Outbound.setTrayName(ocv3ResultDto.getPltCode());
                    fms2MesOCV3Outbound.setWorkOrder(mfgOrderName);
                    fms2MesOCV3Outbound.setFactoryName("4210");
                    List<Fms2MesOCV3Outbound.Container> containers = new ArrayList<>();
                    fms2MesOCV3Outbound.setContainerNameList(containers);
                    ocv3ResultDto.getCells().forEach(cc ->
                    {
                        Fms2MesOCV3Outbound.Container container = new Fms2MesOCV3Outbound.Container();
                        container.setContainerName(cc.getCellBarCode());
                        container.setContainerLocation(cc.getChannelNo() == null?null:cc.getChannelNo().toString());
                        container.setImp3(cc.getIMP() == null?null:cc.getIMP().toString());
                        container.setOcv3(cc.getOCV() == null?null:cc.getOCV().toString());
                        container.setSuccess(cc.getCellState() ==null ?null:cc.getCellState().toString());
                        container.setCathodeVoltage(cc.getNPCV() == null?null:cc.getNPCV().toString());
                        container.setAnodeVoltage(cc.getPPSV() == null?null:cc.getPPSV().toString());
                        container.setLossReason(cc.getErrorCode());
                        container.setStartTime(ocv3ResultDto.getInStation() ==null ?null: DateTimeUtil.getFormatDate(ocv3ResultDto.getInStation(),"yyyy-MM-dd HH:mm:ss"));
                        container.setEndTime(ocv3ResultDto.getOutStation() ==null ?null: DateTimeUtil.getFormatDate(ocv3ResultDto.getOutStation(),"yyyy-MM-dd HH:mm:ss"));
                        containers.add(container);
                    });
                    sendData(c,fms2MesOCV3Outbound,fms2mes.getData());
                }catch (Exception ex)
                {
                    LogUtils.getInstance(OCV3OutDataToMesJob.class).error(ex.getMessage());
                }
            });
        }
    }
}
