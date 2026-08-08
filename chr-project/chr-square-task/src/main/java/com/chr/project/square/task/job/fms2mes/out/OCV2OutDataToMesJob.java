package com.chr.project.square.task.job.fms2mes.out;

import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.result.Result;
import com.chr.common.utils.DateTimeUtil;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.dto.upload.UploadOCV2ResultDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.task.job.fms2mes.DeviceDataToMesAbstract;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.pojo.Fms2MesOCV2Outbound;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OCV2OutDataToMesJob extends DeviceDataToMesAbstract<Fms2MesOCV2Outbound> {
    @Override
    public String getPathCode() {
        return MesConstant.FMS2MESKey.OCV2_OUT.getValue();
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
                    UploadOCV2ResultDto ocv2ResultDto = MyObjectUtils.deserialize(json.toString(),UploadOCV2ResultDto.class);
                    List<String> cellBarCodes =  ocv2ResultDto.getCells().stream().map(e->e.getCellBarCode()).collect(Collectors.toList());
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
                    Fms2MesOCV2Outbound fms2MesOCV2Outbound = new Fms2MesOCV2Outbound();
                    fms2MesOCV2Outbound.setMfgLineName(cellUploadView.getLineNo());
                    fms2MesOCV2Outbound.setEquipmentName(ocv2ResultDto.getDeviceNo());
                    fms2MesOCV2Outbound.setSpecName(ocv2ResultDto.getProcessName());
                    fms2MesOCV2Outbound.setWorkflowName(flowCode);
                    fms2MesOCV2Outbound.setWorkShift(ocv2ResultDto.getWorkShift());
                    fms2MesOCV2Outbound.setTrayName(ocv2ResultDto.getPltCode());
                    fms2MesOCV2Outbound.setWorkOrder(mfgOrderName);
                    fms2MesOCV2Outbound.setFactoryName("4210");
                    List<Fms2MesOCV2Outbound.Container> containers = new ArrayList<>();
                    fms2MesOCV2Outbound.setContainerNameList(containers);
                    ocv2ResultDto.getCells().forEach(cc ->
                    {
                        Fms2MesOCV2Outbound.Container container = new Fms2MesOCV2Outbound.Container();
                        container.setContainerName(cc.getCellBarCode());
                        container.setContainerLocation(cc.getChannelNo() ==null?null:cc.getChannelNo().toString());
                        container.setImp2(cc.getIMP() ==null?null:cc.getIMP().toString());
                        container.setOcv2(cc.getOCV() ==null?null:cc.getOCV().toString());
                        container.setK1(cc.getK1() ==null?null:cc.getK1().toString());
                        container.setSuccess(cc.getCellState() ==null ?null:cc.getCellState().toString());
                        container.setLossReason(cc.getErrorCode());
                        container.setStartTime(ocv2ResultDto.getInStation() ==null ?null: DateTimeUtil.getFormatDate(ocv2ResultDto.getInStation(),"yyyy-MM-dd HH:mm:ss"));
                        container.setEndTime(ocv2ResultDto.getOutStation() ==null ?null: DateTimeUtil.getFormatDate(ocv2ResultDto.getOutStation(),"yyyy-MM-dd HH:mm:ss"));
                        containers.add(container);
                    });
                    sendData(c,fms2MesOCV2Outbound,fms2mes.getData());
                }catch (Exception ex)
                {
                    LogUtils.getInstance(OCV2OutDataToMesJob.class).error(ex.getMessage());
                }
            });
        }
    }
}
