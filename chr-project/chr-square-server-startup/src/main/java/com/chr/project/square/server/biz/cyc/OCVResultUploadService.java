package com.chr.project.square.server.biz.cyc;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseUtil;
import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.dto.upload.UploadOCV2ResultDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.OCV2;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.OCV2Service;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class OCVResultUploadService extends AbstractDeviceParse<UploadOCV2ResultDto > {
    private final static String PROCESS_TO_TABLE = "FMS_PROCESS_TO_TABLE_";
    @Autowired
    private OCV2Service ocv2Service;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private RedisClientService redisClientService;
    @Override
    protected ResponseEntity<Object> execute(UploadOCV2ResultDto device) {
        if (device == null || device.getCells() == null || device.getCells().size() == 0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty((device.getPltCode())))
            return ResponseEntity.error(ErrorCode.TRAY_TRAYNO_ISNULL);
        if(!StringUtil.isNoneEmpty(device.getProcessName())){
            return ResponseEntity.error("传入工序参数为空");
        }
        String tableName = getTableName(device.getProcessName());
        if(!StringUtil.isNoneEmpty(tableName)){
            LogUtils.getInstance(this.getClass()).error("系统没有映射对应的工序表"+device.getProcessName());
            return ResponseEntity.error("系统没有映射对应的工序表");
        }
        PltInfo pltInfo = pltInfoService.selectByTrayNo(device.getPltCode());
        if(pltInfo==null ||  pltInfo.getStatus() != MyConstant.PltStates.BIND.getValue())
            return ResponseEntity.error(MessageFormat.format("当前托盘{0}在FMS不存在组盘记录，或组盘状态不是正常组盘",device.getPltCode()));

        List<String> cellBarCodes = device.getCells().stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        //获取电芯
        List<CellUploadView> cellUploadViewLst = cellUploadService.selectByCellList(cellBarCodes);
        Map<String,String> cellProcess  = cellUploadViewLst.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getProcessCode,(k1, k2)->k2));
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
        //判断电芯类型是否只有一种
        List<String> cellTypes =  cellUploadViewLst.stream().map(c->c.getCellType()).distinct().collect(Collectors.toList());
        if(cellTypes==null || cellTypes.size()==0)
            return ResponseEntity.error("电芯类型为空");
        if(cellTypes.size() > 1)
            return ResponseEntity.error("托盘内的电芯存在多种电芯类型");
        //判断个数是否相同
        if(cellUploadViewLst.size() != device.getCells().size())
            return  ResponseEntity.error("托盘内的电芯与FMS系统个数不一致");

        List<OCV2> datas = new ArrayList<>();
        if(cellUploadView == null){
            ResponseEntity.error("电池信息为空！不存在FMS系统中、电芯条码为：" + device.getCells().get(0).getCellBarCode());
        }
        String cellType = device.getCellType();
        if(!StringUtil.isNoneEmpty(device.getCellType())){
            cellType = cellUploadView.getCellType();
            device.setCellType(cellType);
        }
        Result<ProcessFlow> flowResult = processFlowService.findProcessFlowCellType(cellType, Constant.ReTestState.NORMAL.getValue());
        if(!flowResult.isSuccess())
            return ResponseEntity.error(MessageFormat.format("当前系统未找到指定的工序{0}",device.getProcessName()));
        ProcessFlow processFlow = flowResult.getData();
        //增加一个通道电芯校验
        //=========================================================================
        Map<String,Integer> cellList =  cellUploadViewLst.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getChannel,(k1, k2)->k2));
        //=========================================================================
        for(UploadOCV2ResultDto.SubUploadOCV2ResultDto  dto :device.getCells())
        {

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
            OCV2 data = new OCV2();
            data.saveInit();
            data.setId(BaseUtil.getLongId());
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
            data.setRetest(dto.getRetest()==null? Constant.ReTestState.NORMAL.getValue() :dto.getRetest());
            data.setStatus(MyConstant.DeviceDataState.NEW.getValue());
            datas.add(data);
        }
        return ResponseEntity.success(ocv2Service.insertBatch(datas));
    }
    private String getTableName(String processName){
        String paramKey =   Constant.SYS_PARAMS_PREFIX+ PROCESS_TO_TABLE+processName;
        Object table =  redisClientService.get(paramKey);
        if(table==null) return null;
        return table.toString();
    }
}
