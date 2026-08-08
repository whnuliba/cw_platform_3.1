package com.chr.project.square.server.biz.square;

import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.dto.upload.UploadChargeResultDto;
import com.chr.project.square.fms.dto.upload.UploadDCIRResultDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.ChargeResultService;
import com.chr.project.square.fms.service.DCIRService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HandleUploadChargeResultService extends AbstractDeviceParse<UploadChargeResultDto> {
    @Autowired
    private ChargeResultService chargeResultService;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Override
    protected ResponseEntity<Object> execute(UploadChargeResultDto device) {
        if (device == null || device.getCells() == null || device.getCells().size() == 0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty((device.getPltCode())))
            return ResponseEntity.error(ErrorCode.TRAY_TRAYNO_ISNULL);
        List<ChargeResult> heds = new ArrayList<>();
        List<ChargeResultDts> dtss = new ArrayList<>();

        List<String> cellBarCodes = device.getCells().stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        List<CellUploadView> cellUploadViewLst = cellUploadService.selectByCellList(cellBarCodes);
        if(cellUploadViewLst.size()!=device.getCells().size()){
            return ResponseEntity.error("设备上报的电芯数量和系统记录的电芯数量不匹配，请检查");
        }
        //判断电芯类型是否只有一种
        List<String> cellTypes =  cellUploadViewLst.stream().map(c->c.getCellType()).distinct().collect(Collectors.toList());
        if(cellTypes==null || cellTypes.size()==0)
            return ResponseEntity.error("电芯类型为空");
        if(cellTypes.size() > 1)
            return ResponseEntity.error("托盘内的电芯存在多种电芯类型");
        //判断个数是否相同
        if(cellUploadViewLst.size() != device.getCells().size())
            return  ResponseEntity.error("托盘内的电芯与FMS系统个数不一致");
        CellUploadView cellUploadView = cellUploadViewLst.get(0);
        //获取电芯
        String cellType = device.getCellType();
        if(!StringUtil.isNoneEmpty(device.getCellType())){
            cellType = cellUploadViewLst.get(0).getCellType();
            device.setCellType(cellType);
        }
        Result<ProcessFlow> flowResult = processFlowService.findProcessFlowCellType(cellType, Constant.ReTestState.NORMAL.getValue());
        if(!flowResult.isSuccess())
            return ResponseEntity.error(MessageFormat.format("当前系统未找到指定的工序{0}",device.getProcessName()));
        ProcessFlow processFlow = flowResult.getData();
        List<DCIR> datas = new ArrayList<>();
        for (UploadChargeResultDto.SubChargeResultDto dto :device.getCells()) {
            Long id = BaseUtil.getLongId();
            ChargeResult hed = new ChargeResult();
            hed.saveInit();
            hed.setId(id);
            hed.setTemperature(dto.getTemperature());
            hed.setBeginTime(dto.getBeginTime());
            hed.setEndTime(dto.getEndTime());
            hed.setBeginVoltage(dto.getBeginVoltage());
            hed.setEndVoltage(dto.getEndVoltage());
            hed.setCellBarCode(dto.getCellBarCode());
            hed.setCellState(dto.getCellState());
            hed.setChannelNo(dto.getChannelNo());
            hed.setTotalCapacity(dto.getTotalCapacity());
            hed.setBoxCode(device.getBoxCode());
            hed.setCellType(cellType);
            hed.setProcessName(device.getProcessName());
            hed.setFlowCode(device.getFlowCode());
            hed.setDeviceNo(device.getDeviceNo());
            hed.setInStation(device.getInStation());
            hed.setOutStation(device.getOutStation());
            hed.setPltCode(device.getPltCode());
            hed.setLotNo(cellUploadView.getLotNo());
            hed.setWorkNo(cellUploadView.getOrderNo());
            hed.setLineId(cellUploadView.getLineId());
            hed.setProtectCode(device.getProtectCode());
            hed.setWorkPeople(device.getWorkPeople());
            hed.setWorkShift(device.getWorkShift());
            hed.setVacuum(device.getVacuum());
            hed.setFlowCode(processFlow.getFlowCode());
            hed.setFlowVersion(processFlow.getFlowVersion());
            hed.setRemark(dto.getRemark());
            hed.setStatus(MyConstant.DeviceDataState.NEW.getValue());
            hed.setErrorCode(dto.getErrorCode());
            hed.setRetest(dto.getRetest());
            hed.setCellType(cellTypes.get(0));
            //cellBarCodes.add(dto.getCellBarCode());
            for (ChargeResultDts dts: dto.getResults()) {
                dts.setHedId(id);
                dts.setId(BaseUtil.getLongId());
                dtss.add(dts);
            }
            heds.add(hed);
        }
        return ResponseEntity.success(chargeResultService.handInsertBatch(heds,dtss));
    }
}
