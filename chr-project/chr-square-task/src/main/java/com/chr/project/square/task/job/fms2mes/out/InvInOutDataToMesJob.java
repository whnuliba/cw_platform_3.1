package com.chr.project.square.task.job.fms2mes.out;

import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.dto.InoutFlowDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.task.job.fms2mes.DeviceDataToMesAbstract;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.pojo.Fms2MesInvInOutPo;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/10/22 14:13
 * VERSION 1.0
 */
public class InvInOutDataToMesJob extends DeviceDataToMesAbstract<Fms2MesInvInOutPo> {
    @Autowired
    public RedisClientService redisClientService;
    @Override
    public String getPathCode() {
        return MesConstant.FMS2MESKey.INV_IN_OUT.getValue();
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
                    InoutFlowDto inoutFlowDto =  MyObjectUtils.deserialize(json.toString(), InoutFlowDto.class);
                    //获取线号
                    if(inoutFlowDto==null ||inoutFlowDto.getCells()==null || inoutFlowDto.getCells().size()==0){
                        throw new BussinessException(c+"上传入库数据失败,入库记录未空");
                    }
                    String cellBarCode = inoutFlowDto.getCells().get(0).getCellBarCode();
                    CellUploadView cellUpload =cellUploadService.selectByCellBarCode(cellBarCode);
                    if(cellUpload==null)
                        throw new BussinessException(c+"上传入库数据失败,电芯"+cellBarCode+"不存在");

                    Fms2MesInvInOutPo fms2MesInvInOutPo  = new Fms2MesInvInOutPo();
                    List<Fms2MesInvInOutPo.Cells> cells = new ArrayList<>();
                    fms2MesInvInOutPo.setContainerNameList(cells);
                    fms2MesInvInOutPo.setEquipmentName(inoutFlowDto.getDeviceNo());
                    fms2MesInvInOutPo.setSpecName(inoutFlowDto.getProcessCode());
                    fms2MesInvInOutPo.setTrayName(inoutFlowDto.getTrayNo());
                    fms2MesInvInOutPo.setMfgLineName(cellUpload.getLineNo());
                    fms2MesInvInOutPo.setWorkOrder(cellUpload.getOrderNo());
                    fms2MesInvInOutPo.setFactoryName("4210");
                    if(inoutFlowDto.getIOFlag() == Constant.IOFlags.IN.getValue())//进站
                    {
                        fms2MesInvInOutPo.setStartTime(inoutFlowDto.getInOutTime());//入库时间
                        inoutFlowDto.getCells().forEach(d->{
                            Fms2MesInvInOutPo.Cells cell = new Fms2MesInvInOutPo.Cells();
                            cell.setContainerLocation(d.getChannel()+"");
                            cell.setContainerName(d.getCellBarCode());
                            cell.setSuccess("100");
                            cells.add(cell);
                        });
                        sendData(c,fms2MesInvInOutPo,fms2mes.getData());
                    }else if(inoutFlowDto.getIOFlag() == Constant.IOFlags.OUT.getValue())//出站
                    {
                        inoutFlowDto.getCells().forEach(d->{
                            Fms2MesInvInOutPo.Cells cell = new Fms2MesInvInOutPo.Cells();
                            cell.setContainerLocation(d.getChannel()+"");
                            cell.setContainerName(d.getCellBarCode());
                            cell.setStorageLocation(inoutFlowDto.getRackCode());//货架位置信息
                            cell.setEndTime(inoutFlowDto.getInOutTime());//出库时间
                            cell.setSuccess("100");
                            cells.add(cell);
                        });
                        String url = getOutUrl();
                        sendData(c,fms2MesInvInOutPo,fms2mes.getData(),url);
                    }else
                    {
                        throw new BussinessException(c+"上传数据不合格,IOFlag值为："+inoutFlowDto.getIOFlag());
                    }
                }catch (Exception ex)
                {
                    LogUtils.getInstance(InvInOutDataToMesJob.class).error(ex.getMessage());
                }
            });
        }
    }

    /**
     * 获取出库url
     */
    private String getOutUrl() {
        String code = MesConstant.FMS2MESKey.INV_OUT.getValue();
        String key = Constant.SYS_PARAMS_PREFIX+MesConstant.KEY_PREFIX+code;
        Object path =redisClientService.get(key);
        if(path!=null)
            return path.toString();
        return "";
    }
}
