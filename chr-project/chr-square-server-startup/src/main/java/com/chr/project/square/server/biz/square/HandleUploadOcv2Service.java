package com.chr.project.square.server.biz.square;

import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.dto.upload.UploadOCV2ResultDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.OCV2;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.OCV2Service;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HandleUploadOcv2Service  extends AbstractDeviceParse<UploadOCV2ResultDto> {
    @Autowired
    private OCV2Service ocv2Service;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Override
    protected ResponseEntity<Object> execute(UploadOCV2ResultDto device) {
        if (device == null || device.getCells() == null || device.getCells().size() == 0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty((device.getPltCode())))
            return ResponseEntity.error(ErrorCode.TRAY_TRAYNO_ISNULL);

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
        List<OCV2> datas = new ArrayList<>();
        for(UploadOCV2ResultDto.SubUploadOCV2ResultDto  dto :device.getCells())
        {
            OCV2 data = new OCV2();
            data.saveInit();
            Long id = BaseUtil.getLongId();
            data.setId(id);
            data.setCellType(cellType);
            data.setLotNo(cellUploadView.getLotNo());
            data.setWorkNo(cellUploadView.getOrderNo());
            data.setWorkShift(device.getWorkShift());
            data.setDeviceState(device.getDeviceState());
            data.setInStation(device.getInStation());
            data.setOutStation(device.getOutStation());
            data.setWorkPeople(device.getWorkPeople());
            data.setTrayCode(device.getPltCode());
            data.setDeviceNo(device.getDeviceNo());
            data.setLineId(cellUploadView.getLineId());
            data.setProcessName(device.getProcessName());
            data.setCellBarCode(dto.getCellBarCode());
            data.setChannelNo(dto.getChannelNo());
            data.setCellState(dto.getCellState());
            data.setFlowVersion(processFlow.getFlowVersion());
            data.setOCV(dto.getOCV());
            data.setIMP(dto.getIMP());
            data.setErrorCode(dto.getErrorCode());
            data.setRemark(dto.getRemark());
            data.setK1(dto.getK1());
            data.setRetest(dto.getRetest());
            data.setStatus(MyConstant.DeviceDataState.NEW.getValue());
            datas.add(data);
        }
        return ResponseEntity.success(ocv2Service.handInsertBatch(datas));
    }
}
