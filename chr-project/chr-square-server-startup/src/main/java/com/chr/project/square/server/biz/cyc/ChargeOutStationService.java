package com.chr.project.square.server.biz.cyc;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.dto.upload.cyc.CycChargeResultDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.pojo.CellUploadPo;
import com.chr.project.square.fms.service.*;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Class ChargeOutStationService
 * @author: wanghao
 * @Date:2022/3/15 14:16
 * @Version 1.0 化成出站
 */
public class ChargeOutStationService   extends AbstractDeviceParse<CycChargeResultDto> {
    @Autowired
    private ChargeResultService chargeResultService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private CellMainDataService cellMainDataService;
    @Override
    protected ResponseEntity<Object> execute(CycChargeResultDto device) {
        //检查当前托盘是否已经绑定组盘，若托盘未组盘禁止上报数据
        List<ChargeResult> heds = new ArrayList<>();
        List<ChargeResultDts> dtss = new ArrayList<>();
        if(!StringUtil.isNoneEmpty((device.getPltCode())))
            return ResponseEntity.error(ErrorCode.TRAY_TRAYNO_ISNULL);
        PltInfo pltInfo = pltInfoService.selectByTrayNo(device.getPltCode());
        if(pltInfo==null ||  pltInfo.getStatus() != MyConstant.PltStates.BIND.getValue())
            return ResponseEntity.error(MessageFormat.format("当前托盘{0}在FMS不存在组盘记录，或组盘状态不是正常组盘",device.getPltCode()));
        List<String> cellBarCodes = new ArrayList<>();

        if(device.getCells() == null || device.getCells().size() < 1){
            return ResponseEntity.error("当前传输电芯信息为空！");
        }

        cellBarCodes = device.getCells().stream().map(c->c.getCell()).collect(Collectors.toList());
        //获取电芯
        List<CellUploadPo> cellUploadViewLst= cellUploadService.selectCellStateByCells(cellBarCodes);

        Map<String,String> cellProcess  = cellUploadViewLst.stream().collect(Collectors.toMap(CellUploadPo::getCellBarCode,CellUploadPo::getProcessCode,(k1, k2)->k2));
//        Map<String,String> cellStopProcess  = cellUploadViewLst.stream().filter(c->StringUtil.isNoneEmpty(c.getStopProcessCode())).collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getStopProcessCode,(k1,k2)->k2));
        if(cellUploadViewLst.size()!=device.getCells().size()){
            return ResponseEntity.error("设备上报的电芯数量和系统记录的电芯数量不匹配，请检查");
        }
        //==================托盘校验开始============================================
        List<Long> trayNos = cellUploadViewLst.stream().map(c->c.getTrayId()).distinct().collect(Collectors.toList());
        if(trayNos.size()==0)
            return ResponseEntity.error("当前电芯实际托盘不存在，可能已经解盘");
        if(trayNos.size()>1){
            String msg = MessageFormat.format("当前电芯存在多个托盘{0}", JSON.toJSONString(trayNos));
            LogUtils.getInstance(this.getClass()).error(msg);
            return ResponseEntity.error(msg);
        }
        if(trayNos.size()==1 && !StringUtil.isNoneEmpty(trayNos.get(0)))
        {
            return ResponseEntity.error("当前电芯实际托盘不存在，可能已经解盘");
        }
        Long trayId = trayNos.get(0);
        CellUploadPo cellUploadView =  cellUploadViewLst.get(0);// cellUploadService.selectByCellBarCode(device.getCells().get(0).getCellBarCode());
        if(!trayId.equals(pltInfo.getTrayId())){
            String msg = MessageFormat.format("当前托盘{0}，和实际主盘的托盘信息不匹配，不是同一个托盘",device.getPltCode(),pltInfo.getTrayNo());
            LogUtils.getInstance(this.getClass()).error(msg);
            return ResponseEntity.error(msg);
        }
        //===============================托盘校验结束==============================================
        String cellType = device.getCellType();
        Long cellTypeId =cellUploadViewLst.get(0).getCellTypeId();
        if(cellUploadView == null){
            return  ResponseEntity.error("电池信息为空！不存在FMS系统中、电芯条码为：" + device.getCells().get(0).getCell());
        }
        if(!StringUtil.isNoneEmpty(device.getCellType())){
            CellMainData cellMainData = cellMainDataService.selectCellMainById(cellTypeId);
            if(cellMainData==null)
                return ResponseEntity.error("当前电芯型蛤已经不存在，请确认是否被强制删除，或者遗留电芯");
            cellType = cellMainData.getCellType();
            device.setCellType(cellType);
        }
        Result<ProcessFlow> flowResult = processFlowService.findProcessFlowCellType(cellType, Constant.ReTestState.NORMAL.getValue());
        if(!flowResult.isSuccess())
            return ResponseEntity.error(MessageFormat.format("当前系统未找到指定的工序{0}",device.getProcessName()));
        ProcessFlow processFlow = flowResult.getData();
        //=========================================================================
        Map<String,Integer> cellList =  cellUploadViewLst.stream().collect(Collectors.toMap(CellUploadPo::getCellBarCode,CellUploadPo::getChannel,(k1, k2)->k2));
        //=========================================================================

        for (CycChargeResultDto.SubChargeResultDto dto :device.getCells()) {
            //只要存在通道电芯不一致
            if(!cellList.containsKey(dto.getCell()))
                return ResponseEntity.error(MessageFormat.format("当前设备上传的电芯{0}在系统不存在记录",dto.getCell()));
            if(cellList.get(dto.getCell())==null ||cellList.get(dto.getCell())==0 || !cellList.get(dto.getCell()).equals(dto.getCh()))
                return ResponseEntity.error(MessageFormat.format("当前上传的电芯{0}通道{1}和系统记录的实际通道{2}不一致，请人工确认检查",
                        dto.getCell(),dto.getCh(),cellList.get(dto.getCell())));
            //工序判断
            if(!cellProcess.containsKey(dto.getCell()) || !device.getProcessName().equals(cellProcess.get(dto.getCell())))
                continue;
            Long id = BaseUtil.getLongId();
            ChargeResult hed = new ChargeResult();
            hed.saveInit();
            hed.setId(id);
            hed.setTemperature(dto.getT());
            hed.setBeginTime(dto.getBt());
            hed.setEndTime(dto.getEt());
            hed.setBeginVoltage(dto.getBv());
            hed.setEndVoltage(dto.getEv());
            hed.setCellBarCode(dto.getCell());
            hed.setCellState(dto.getState());
            hed.setChannelNo(dto.getCh());
            hed.setTotalCapacity(dto.getCap());
            hed.setBoxCode(device.getBoxCode());
            hed.setCellType(cellType);
            hed.setProcessName(device.getProcessName());
            hed.setFlowCode(device.getFlowCode());
            hed.setDeviceNo(device.getDeviceNo());
            hed.setInStation(device.getInStation());
            hed.setOutStation(device.getOutStation());
            hed.setPltCode(device.getPltCode());
            hed.setLotNo(cellUploadView.getLotNo());
            hed.setWorkNo("#");
            hed.setLineId(cellUploadView.getLineId());
            hed.setProtectCode(device.getProtectCode());
            hed.setWorkPeople(device.getWorkPeople());
            hed.setWorkShift(device.getWorkShift());
            hed.setVacuum(device.getVacuum());
            hed.setFlowCode(processFlow.getFlowCode());
            hed.setFlowVersion(processFlow.getFlowVersion());
            hed.setRemark(dto.getMark());
            hed.setStatus(MyConstant.DeviceDataState.NEW.getValue());
            hed.setErrorCode(dto.getErr());
            hed.setRetest(device.getRetest());
            //cellBarCodes.add(dto.getCellBarCode());
            for (CycChargeResultDto.CellStep dts: dto.getSteps()) {
                ChargeResultDts chargeResultDts = new ChargeResultDts();
                chargeResultDts.setHedId(id);
                chargeResultDts.setId(BaseUtil.getLongId());
                chargeResultDts.setStartCapacity(dts.getBca());
                chargeResultDts.setStopCapacity(dts.getEca());
                chargeResultDts.setStartTime(dts.getBt());
                chargeResultDts.setStopTime(dts.getEt());
                chargeResultDts.setStartCurrent(dts.getBc());
                chargeResultDts.setStopCurrent(dts.getEc());
                chargeResultDts.setStartEnergy(dts.getBe());
                chargeResultDts.setStopEnergy(dts.getEe());
                chargeResultDts.setStartVoltage(dts.getBv());
                chargeResultDts.setStopVoltage(dts.getEv());
                chargeResultDts.setSequence(dts.getSeq());
                chargeResultDts.setTemperature(dts.getT());
                dtss.add(chargeResultDts);
            }
            heds.add(hed);
        }
        //查看电芯型号是否一致，通道是否一致
        List<Long> cellTypes = cellUploadViewLst.stream().map(c->c.getCellTypeId()).distinct().collect(Collectors.toList());
        if(cellTypes.size()>1)
            return ResponseEntity.error("当前上报的数据存在多个电芯型号，请检查");
        final String _cellType=cellType;
        heds.forEach(c->c.setCellType(_cellType));
        return ResponseEntity.success(chargeResultService.insertBatch(heds,dtss));
    }
}
