package com.chr.project.square.task.job.fms2mes.out;

import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.dto.upload.UploadSecondLiquidDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.task.job.fms2mes.DeviceDataToMesAbstract;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.pojo.Fms2MesSecondLiquidOutPo;

import java.util.ArrayList;
import java.util.List;

/**
 * ClassName SecondLiquidOutDataToMesJob
 * Description
 * Create by 王浩
 * Date 2021/9/25 10:53
 */
public class SecondLiquidOutDataToMesJob  extends DeviceDataToMesAbstract<Fms2MesSecondLiquidOutPo> {
    @Override
    public String getPathCode() {
        return MesConstant.FMS2MESKey.SECOND_LIQUID_OUT.getValue();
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
                    UploadSecondLiquidDto uploadSecondLiquidDto = MyObjectUtils.deserialize(json.toString(),UploadSecondLiquidDto.class);
                    if(uploadSecondLiquidDto == null)
                        return;
                    uploadSecondLiquidDto.datas.forEach(cc->{
                        CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(cc.getCellBarCode());
                        //获取到工单号
                        String mfgOrderName=cellUploadView.getMfgOrderName();
                        Result<ProcessFlow> result = processFlowService.findProcessFlowCellType(cellUploadView.getCellType(),Constant.ReTestState.NORMAL.getValue());
                        if(!result.isSuccess())
                            return;
                        ProcessFlow processFlow = result.getData();
                        String flowCode = processFlow.getFlowCode();//获取流程编码
                        Fms2MesSecondLiquidOutPo fms2MesSecondLiquidOutPo = new Fms2MesSecondLiquidOutPo();
                        fms2MesSecondLiquidOutPo.setMfgLineName(cellUploadView.getLineNo());
                        fms2MesSecondLiquidOutPo.setEquipmentName(cc.getDeviceNo());
                        fms2MesSecondLiquidOutPo.setSpecName(cc.getProcessName());
                        fms2MesSecondLiquidOutPo.setWorkflowName(flowCode);
                        fms2MesSecondLiquidOutPo.setWorkShift(cc.getWorkShift());
                        fms2MesSecondLiquidOutPo.setTrayName(null);
                        fms2MesSecondLiquidOutPo.setFactoryName("4210");
                        fms2MesSecondLiquidOutPo.setWorkOrder(mfgOrderName);
                        List<Fms2MesSecondLiquidOutPo.Cells> cells = new ArrayList<>();
                        fms2MesSecondLiquidOutPo.setContainerNameList(cells);
                        Fms2MesSecondLiquidOutPo.Cells _cells = new Fms2MesSecondLiquidOutPo.Cells();
                        _cells.setContainerName(cc.getCellBarCode());
                        _cells.setSuccess(cc.getCellState());
                        _cells.setLossReason(cc.getErrorCode());
                        _cells.setContainerLocation(null);
                        _cells.setElectrolyteHfContent(cc.getElectrolyteContent());
                        _cells.setElectrolyteWaterContent(cc.getWaterRate());
                        _cells.setFillingBeforeVacuum(cc.getVacuumBeforeInjection());
                        _cells.setBackHeAfterVacuum(cc.getRackHeRate());
                        _cells.setSecondFillingTime(cc.getLiquidTime());
                        _cells.setFillingBeforeWeight(cc.getCellBeforeWeight());
                        _cells.setFillingAfterWeight(cc.getCellAfterWeight());
                        _cells.setElectrolyteHoldQty(cc.getElecRate());
                        _cells.setElectrolyteContainer(cc.getBnNo());
                        _cells.setStartTime(cc.getInStation());
                        _cells.setEndTime(cc.getOutStation());
                        _cells.setTemperature(cc.getTemp());
                        _cells.setHumidity(cc.getHumidity());
                        _cells.setAirCleanliness(cc.getAirClean());
                        _cells.setStandLocation(cc.getStandSta());
                        _cells.setFillingLocation(cc.getLiquidSta());
                        _cells.setCapName(cc.getCupNo());
                        _cells.setFillingPumpName(null);
                        _cells.setFillingQty(cc.getLiquidRate());
                        _cells.setFillingVacuum(cc.getVacuum());
                        _cells.setFillingCupLeakRate(cc.getLiquidNozzle());
                        _cells.setFillingPumpCoils(cc.getPumpNum());
                        _cells.setFillingPumpSpeed(cc.getPumpSpeed());
                        _cells.setElectrolyteStoreTime(cc.getElecStorageTime());
                        _cells.setFlatPressure(cc.getRollePress());
                        _cells.setPressureUpProtect(cc.getRolleUpLimit());
                        _cells.setSuckVacuum(cc.getPumpVacuum());
                        _cells.setFillBackHePressure(null);
                        _cells.setNailContainer(cc.getBnNo());
                        cells.add(_cells);
                        sendData(c,fms2MesSecondLiquidOutPo,fms2mes.getData());
                    });

                }catch (Exception ex){
                    LogUtils.getInstance(SecondLiquidOutDataToMesJob.class).error(ex.getMessage());
                }
            });
        }
        //获取值
    }
}
