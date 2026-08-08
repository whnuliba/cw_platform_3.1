package com.chr.project.square.server.biz.square;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.ChargeResultService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.fms.dto.upload.UploadChargeResultDto;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 化成结果数据上传
 * @author wanghao
 * @date 2021/8/12 10:22
 * VERSION 1.0
 * 1.根据托盘号查询组盘信息（需要存在组盘信息）
 * 2.判断设备发送过来的电池信息数量大于1
 * 3.根据第一个电池条码查询到电池信息
 * 4.根据电芯类型查询到工艺流程（需要存在）
 * 5.根据设备所有电池条码查询电池信息，判断是否存在多种电芯类型（只能一种）
 * 6.更新数据，如果之前已存在将之前的更新为old,插入新的数据
 * 7.根据电芯类型和工序编码，查询下一步骤的工序（需要存在）
 * 8.根据工序编码，查询当前步骤的工序（需要存在）
 * 9.更新电池信息工序为下一步骤工序
 */
public class ChargeResultUploadService  extends AbstractDeviceParse<UploadChargeResultDto> {
    @Autowired
    private ChargeResultService chargeResultService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Override
    protected ResponseEntity<Object> execute(UploadChargeResultDto device) {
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
            ResponseEntity.error("当前传输电芯信息为空！");
        }

        cellBarCodes = device.getCells().stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        //获取电芯
        List<CellUploadView> cellUploadViewLst = cellUploadService.selectByCellList(cellBarCodes);
        Map<String,String> cellProcess  = cellUploadViewLst.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getProcessCode,(k1,k2)->k2));
        Map<String,String> cellStopProcess  = cellUploadViewLst.stream().filter(c->StringUtil.isNoneEmpty(c.getStopProcessCode())).collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getStopProcessCode,(k1,k2)->k2));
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
        CellUploadView cellUploadView =  cellUploadViewLst.get(0);// cellUploadService.selectByCellBarCode(device.getCells().get(0).getCellBarCode());
        if(!trayId.equals(pltInfo.getTrayId())){
            String msg = MessageFormat.format("当前托盘{0}，和实际主盘的托盘信息不匹配，不是同一个托盘",device.getPltCode(),cellUploadView.getTrayNo());
            LogUtils.getInstance(this.getClass()).error(msg);
            return ResponseEntity.error(msg);
        }
        //===============================托盘校验结束==============================================
        String cellType = device.getCellType();
        if(cellUploadView == null){
            ResponseEntity.error("电池信息为空！不存在FMS系统中、电芯条码为：" + device.getCells().get(0).getCellBarCode());
        }
        if(!StringUtil.isNoneEmpty(device.getCellType())){
            cellType = cellUploadView.getCellType();
            device.setCellType(cellType);
        }
        Result<ProcessFlow> flowResult = processFlowService.findProcessFlowCellType(cellType, Constant.ReTestState.NORMAL.getValue());
        if(!flowResult.isSuccess())
            return ResponseEntity.error(MessageFormat.format("当前系统未找到指定的工序{0}",device.getProcessName()));
        ProcessFlow processFlow = flowResult.getData();
        //=========================================================================
        Map<String,Integer> cellList =  cellUploadViewLst.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getChannel,(k1, k2)->k2));
        //=========================================================================

        for (UploadChargeResultDto.SubChargeResultDto dto :device.getCells()) {
            //只要存在通道电芯不一致
            if(!cellList.containsKey(dto.getCellBarCode()))
                return ResponseEntity.error(MessageFormat.format("当前设备上传的电芯{0}在系统不存在记录",dto.getCellBarCode()));
            if(cellList.get(dto.getCellBarCode())==null ||cellList.get(dto.getCellBarCode())==0 || !cellList.get(dto.getCellBarCode()).equals(dto.getChannelNo()))
                return ResponseEntity.error(MessageFormat.format("当前上传的电芯{0}通道{1}和系统记录的实际通道{2}不一致，请人工确认检查",
                        dto.getCellBarCode(),dto.getChannelNo(),cellList.get(dto.getCellBarCode())));
            //工序判断
            if(!cellProcess.containsKey(dto.getCellBarCode()) || !device.getProcessName().equals(cellProcess.get(dto.getCellBarCode())))
              continue;
            if(cellStopProcess.containsKey(dto.getCellBarCode()) && device.getProcessName().equals(cellStopProcess.get(dto.getCellBarCode())))
              continue;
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
            //cellBarCodes.add(dto.getCellBarCode());
            for (ChargeResultDts dts: dto.getResults()) {
                dts.setHedId(id);
                dts.setId(BaseUtil.getLongId());
                dtss.add(dts);
            }
            heds.add(hed);
        }
       //查看电芯型号是否一致，通道是否一致
        List<String> cellTypes = cellUploadViewLst.stream().map(c->c.getCellType()).distinct().collect(Collectors.toList());
        if(cellTypes.size()>1)
            return ResponseEntity.error("当前上报的数据存在多个电芯型号，请检查");
        heds.forEach(c->c.setCellType(cellTypes.get(0)));
        return ResponseEntity.success(chargeResultService.insertBatch(heds,dtss));
    }
}
