package com.chr.project.square.server.biz.square;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.ProcessFlowMapper;
import com.chr.project.square.fms.pojo.SelectPo;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.DCIRService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;
import com.chr.project.square.fms.dto.upload.UploadDCIRResultDto;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
/**
 * 1.判断当前传输数据是否又电芯。
 * 2.判断当前接收数据托盘编号是否为空。如不为空，获取托盘信息，判断托盘是否为正常阻盘。
 * 3.通过托盘编号获取托盘所有电芯信息，判断是否又电芯。通过数据获取托盘类型，判断类型是否一致
 * 4.判断获取托盘类型是否大于1，大于抛出异常。判断接受电芯个数与托盘查出电芯个数是否相同
 * 5.通过接受电芯条码查询数据库是否存在当前电芯信息。
 * 6.通过托盘编号和托盘状态获取当前托盘工序流程，
 * 7.数据注入POJO写入数据库
 *
 * */
public class DCIRResultUploadService  extends AbstractDeviceParse<UploadDCIRResultDto> {
    private static String SELECT_PROCESS_CODE=null;//"G7017";需要筛选的工序
    @Autowired
    private DCIRService dcirService;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private PltInfoService pltInfoService;

    @Autowired
    private ProcessFlowMapper processFlowMapper;
    @Override
    protected ResponseEntity<Object> execute(UploadDCIRResultDto device) {
        if (device == null || device.getCells() == null ||device.getCells().size() == 0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty((device.getPltCode())))
            return ResponseEntity.error(ErrorCode.TRAY_TRAYNO_ISNULL);
        PltInfo pltInfo = pltInfoService.selectByTrayNo(device.getPltCode());
        if(pltInfo==null ||  pltInfo.getStatus() != MyConstant.PltStates.BIND.getValue())
            return ResponseEntity.error(MessageFormat.format("当前托盘{0}在FMS不存在组盘记录，或组盘状态不是正常组盘",device.getPltCode()));
        List<String> cellBarCodes = device.getCells().stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        //获取电芯
        List<CellUploadView> cellUploadViewLst = cellUploadService.selectByCellList(cellBarCodes);
        Map<String,String> cellProcess  = cellUploadViewLst.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getProcessCode,(k1, k2)->k2));
        Map<String,String> cellStopProcess  = cellUploadViewLst.stream().filter(c->StringUtil.isNoneEmpty(c.getStopProcessCode())).collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getStopProcessCode,(k1,k2)->k2));
        Map<String,CellUploadView> cellUploadViewMap = cellUploadViewLst.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode,c->c));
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
        List<DCIR> datas = new ArrayList<>();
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
        /**
         * 处理筛选的部分
         */
        Result<List<ProcessFlowView>> listResult =  processFlowService.getProcessFlows(cellType);
        if(!listResult.isSuccess())
            throw new BussinessException("型号"+cellType+"未配置实际工艺");
        List<ProcessFlowView>  processFlowViews = listResult.getData();
        SelectPo.SelectDts selectDts = null;
        //获取到需要分选的工序编码,一般设置索引为1的是
        String selectProcessCode = SELECT_PROCESS_CODE;
        if(StringUtil.isNoneEmpty(selectProcessCode)){
            Optional<ProcessFlowView> optional = processFlowViews.stream().filter(c->selectProcessCode.trim().equals(c.getProcessCode())).findFirst();
            if(optional.isPresent()){
                ProcessFlowView processFlowView = optional.get();
                String content = processFlowMapper.findProcessContentByFlow(processFlowView.getFlowCode(), selectProcessCode);
                SelectPo selectPo =  JSON.parseObject(content,SelectPo.class);
                selectDts = selectPo.getPp();
            }
        }
        //增加一个通道电芯校验
        //=========================================================================
        Map<String,Integer> cellList =  cellUploadViewLst.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getChannel,(k1, k2)->k2));
        //=========================================================================
        for(UploadDCIRResultDto.SubUploadDCIRResultDto  dto :device.getCells())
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
            DCIR data = new DCIR();
            data.saveInit();
            data.setId(BaseUtil.getLongId());
            data.setLotNo(cellUploadView.getLotNo());
            data.setCellType(cellType);
            data.setWorkShift(device.getWorkShift());
            data.setDeviceNo(device.getDeviceNo());
           // data.setDeviceState(device.getDeviceState());
            data.setInStation(device.getInStation());
            data.setOutStation(device.getOutStation());
            data.setWorkPeople(device.getWorkPeople());
            data.setTrayCode(device.getPltCode());
            data.setProcessName(device.getProcessName());
            data.setLineId(cellUploadView.getLineId());
            data.setCellBarCode(dto.getCellBarCode());
            data.setChannelNo(dto.getChannelNo());
            data.setCellState(dto.getCellState());
            data.setTestCurrent(dto.getTestI());
            //计算分选
            //电压上线
            /**
             * 处理筛选
             */
            selectDts =null;
            if(selectDts!=null && CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(dto.getCellState()))
              && cellUploadViewMap.containsKey(dto.getCellBarCode()) && cellUploadViewMap.get(dto.getCellBarCode())!=null
              && CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellUploadViewMap.get(dto.getCellBarCode()).getCellState()))
            ){
                CellUploadView cell = cellUploadViewMap.get(dto.getCellBarCode());
                double vUp = selectDts.getCapacityUp();
                double vLow = selectDts.getVoltageLow();
                double cUp = selectDts.getCapacityUp();
                double cLow = selectDts.getCapacityLow();
                double irLow = selectDts.getIRLow();
                double irUp = selectDts.getIRUp();
                if(cell.getOcv2()!=null && cell.getCapacity()!=null && cell.getIr2()!=null){
                    double v2 =  cell.getOcv2().doubleValue();
                    double capacity  =cell.getCapacity().doubleValue();
                    double ir = cell.getIr2().doubleValue();
                    if(v2>vUp || v2<vLow)
                        data.setCellState(Constant.CellStates.SELECT_V_EXP.getValue());
                    if(capacity>cUp || capacity<cLow)
                        data.setCellState(Constant.CellStates.SELECT_V_EXP.getValue());
                    if(ir>irUp || ir<irLow)
                        data.setCellState(Constant.CellStates.SELECT_V_EXP.getValue());
                }else{
                    data.setCellState(Constant.CellStates.SELECT_V_EXP.getValue());
                }
            }
            data.setOCV(dto.getOCV());
            data.setFlowVersion(processFlow.getFlowVersion());
            data.setDCIRValue(dto.getDCIR());
            data.setTestTime(dto.getTestTime());
            data.setRemark(dto.getRemark());
            data.setRetest(dto.getRetest()==null? Constant.ReTestState.NORMAL.getValue() :dto.getRetest());
            data.setErrorCode(dto.getErrorCode());
            data.setStatus(MyConstant.DeviceDataState.NEW.getValue());
            datas.add(data);
        }
        return ResponseEntity.success(dcirService.insertBatch(datas));
    }
}
