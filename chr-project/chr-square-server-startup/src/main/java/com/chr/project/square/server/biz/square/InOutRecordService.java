package com.chr.project.square.server.biz.square;

import com.chr.base.BaseUtil;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.dto.InoutFlowDto;
import com.chr.project.square.fms.dto.PltOutStationCheckDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.service.*;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.MyConstant;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * ClassName InOutRecordService
 * Description 常温静置，高温静置,出入库流程
 * Create by 王浩
 * Date 2021/7/2 9:56
 * 出入库只上传数据（1.WCS在把货物放入库中，会调用入库 2.WCS把货物放到下架站台，会调用出库）
 * 1.根据托盘号查询组盘信息
 * 2.根据第一块电池条码 查询电池信息（需要存在）
 * 3.根据电池类型查询工艺（需要存在）
 * 4.如果入库增加InFlowInfo 记录
 * 5.如果出库，先查出入库Id,然后增加OutFlowInfo记录
 *
 */
public class InOutRecordService  extends AbstractDeviceParse<InoutFlowDto> {
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private TrayOrToolInfoService trayOrToolInfoService;
    @Resource(name = "inoutFlowInfo1Service")
    private InoutFlowInfoService inoutFlowInfoService;
    @Resource(name = "inoutFlowInfo2Service")
    private InoutFlowInfoService inoutFlowInfo2Service;
    @Resource(name = "inoutFlowInfo3Service")
    private InoutFlowInfoService inoutFlowInfo3Service;
    @Resource(name = "inoutFlowInfo4Service")
    private InoutFlowInfoService inoutFlowInfo4Service;
    @Resource(name = "inoutFlowInfo5Service")
    private InoutFlowInfoService inoutFlowInfo5Service;
    @Resource(name = "inoutFlowInfo6Service")
    private InoutFlowInfoService inoutFlowInfo6Service;
    @Resource(name = "inoutFlowInfo7Service")
    private InoutFlowInfoService inoutFlowInfo7Service;
    @Resource(name = "inoutFlowInfo8Service")
    private InoutFlowInfoService inoutFlowInfo8Service;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private CellUploadService cellUploadService;

    @Override
    protected ResponseEntity<Object> execute(InoutFlowDto device) {
        if(device==null || !StringUtil.isNoneEmpty(device.getRackCode()) || !StringUtil.isNoneEmpty(device.getProcessCode())
          || !StringUtil.isNoneEmpty(device.getTrayNo()) || device.getInOutTime()==null )
        {
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }

        if(device.getCells()==null || device.getCells().size()==0){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        Long actId = 0l;
        Long trayId =0l;
        //获取托盘
        PltInfo pltInfo = pltInfoService.selectByTrayNo(device.getTrayNo());
        if(pltInfo ==null){
            TrayOrToolInfo toolInfo = trayOrToolInfoService.selectByTrayNo(device.getTrayNo());
            if(toolInfo==null){
                return ResponseEntity.error(MessageFormat.format("当前托盘{0}没有找到组盘信息",device.getTrayNo()));
            }
            trayId=toolInfo.getId();
        }
        if(null!=pltInfo) actId = pltInfo.getActId();
        //获取工艺
        CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(device.getCells().get(0).getCellBarCode());
        if(cellUploadView == null){
            ResponseEntity.error("电池信息为空！不存在FMS系统中、电芯条码为：" + device.getCells().get(0).getCellBarCode());
        }
        String cellType = cellUploadView.getCellType();
        Result<ProcessFlow> flowResult = processFlowService.findProcessFlowCellType(cellType,Constant.ReTestState.NORMAL.getValue());
         if(!flowResult.isSuccess())
             return ResponseEntity.error(MessageFormat.format("当前系统未找到指定的工序{0}",device.getProcessCode()));
        ProcessFlow processFlow = flowResult.getData();
        List<InoutFlowBase> inoutFlowBases = new ArrayList<>();
        for (BindCellDto cell : device.getCells()){
            InoutFlowBase inoutFlowBase = new InoutFlowBase();
            inoutFlowBase.saveInit();
            inoutFlowBase.setId(BaseUtil.getLongId());
            inoutFlowBase.setActId(actId);
            inoutFlowBase.setTrayId(trayId);
            inoutFlowBase.setCellBarCode(cell.getCellBarCode());
            inoutFlowBase.setProcessCode(device.getProcessCode());
            inoutFlowBase.setChannel(cell.getChannel());
            inoutFlowBase.setTrayNo(device.getTrayNo());
            inoutFlowBase.setRackCode(device.getRackCode());
            inoutFlowBase.setDeviceNo(device.getDeviceNo());
            inoutFlowBase.setIOFlag(device.getIOFlag());
            inoutFlowBase.setInOutTime(device.getInOutTime());
            inoutFlowBase.setFlowVersion(processFlow.getFlowVersion());
            inoutFlowBase.setLineId(cellUploadView.getLineId());
            inoutFlowBases.add(inoutFlowBase);
        }
        Result<Integer> result = new Result<>(false,null,null);
        switch (device.getProcessCode()){
            case "G7001"://高温1
                result =inoutFlowInfoService.batchSave(inoutFlowBases);
                break;
            case "G7005"://高温2
                result =inoutFlowInfo2Service.batchSave(inoutFlowBases);
                break;
            case "G7010"://常温1
                result =inoutFlowInfo3Service.batchSave(inoutFlowBases);
                break;
            case "G7012"://常温2
                result =inoutFlowInfo4Service.batchSave(inoutFlowBases);
                break;
            case "G7016"://半成品库
                result =inoutFlowInfo5Service.batchSave(inoutFlowBases);
                if(result.isSuccess()&&device.getIOFlag()== Constant.IOFlags.IN.getValue()){
                    //需要报工,处理报工的业务
                    WmsInStorageCompleteService wmsInStorageCompleteService = (WmsInStorageCompleteService) ApplicationContextUtils.getBean( MyConstant.BEAN_SUBMIT_CELL_SAP);
                    PltOutStationCheckDto pltOutStationCheckDto = new PltOutStationCheckDto();
                    pltOutStationCheckDto.setDeviceNo(device.getDeviceNo());
                    pltOutStationCheckDto.setProcessCode(device.getProcessCode());
                    pltOutStationCheckDto.setRackCode(device.getRackCode());
                    pltOutStationCheckDto.setTrayNo(device.getTrayNo());
                    pltOutStationCheckDto.setCells(device.getCells());
                    ResponseEntity responseEntity =  wmsInStorageCompleteService.execute(pltOutStationCheckDto);
                    return responseEntity;
                }
                break;
            case "G7003"://负压化成
                result =inoutFlowInfo6Service.batchSave(inoutFlowBases);
                break;
            case "G7009"://分容
                result =inoutFlowInfo7Service.batchSave(inoutFlowBases);
                break;
            case "G7014"://补电
                result =inoutFlowInfo8Service.batchSave(inoutFlowBases);
                break;
        }
        if(!result.isSuccess())
            return ResponseEntity.error(result.getMessage());
        return ResponseEntity.success(result.getData());
    }
}
