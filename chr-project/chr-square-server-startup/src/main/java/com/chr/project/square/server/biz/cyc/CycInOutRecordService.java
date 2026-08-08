package com.chr.project.square.server.biz.cyc;

import com.alibaba.fastjson.JSON;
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
import com.chr.project.square.fms.dto.cyc.CycInoutFlowDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.service.*;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.MyConstant;
import com.chr.project.square.server.biz.square.WmsInStorageCompleteService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
 *  圆柱特点：常温用1，高温用2 充放电用3
 */
public class CycInOutRecordService extends AbstractDeviceParse<List<CycInoutFlowDto>> {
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
    @Autowired
    private LineInfoService lineInfoService;
    @Autowired
    private CellMainDataService cellMainDataService;

    @Override
    protected ResponseEntity<Object> execute(List<CycInoutFlowDto> devices) {
        if(devices==null || devices.size()==0){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        Long lineId = null;
        String cellType =null;
        List<InoutFlowBase> inoutFlowBases = new ArrayList<>();
        List<String> processCodes = devices.stream().map(c->c.getProcessCode()).distinct().collect(Collectors.toList());
        if(processCodes.size()>1)
            return ResponseEntity.error("请求的托盘存在不同的工艺，请检查"+ JSON.toJSONString(processCodes));
        for (CycInoutFlowDto device:devices) {
            if(device==null || !StringUtil.isNoneEmpty(device.getRackCode()) || !StringUtil.isNoneEmpty(device.getProcessCode())
                    || !StringUtil.isNoneEmpty(device.getTrayNo()) || device.getInOutTime()==null )
            {
                return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
            }
            processCodes.add(device.getProcessCode());
            Long actId = 0l;
            Long trayId =0l;
            //获取托盘
            PltInfo pltInfo = pltInfoService.selectByTrayNo(device.getTrayNo());
            if(pltInfo ==null){
                return ResponseEntity.error(MessageFormat.format("当前托盘{0}没有找到组盘信息",device.getTrayNo()));
            }

            if(null!=pltInfo)
            {
                actId = pltInfo.getActId();
            }
            if(lineId==null){
                LineInfo lineInfo = lineInfoService.selectByLineNo(pltInfo.getLineNo());
                if(lineInfo==null)
                    return ResponseEntity.error(MessageFormat.format("当前托盘{0}没有找到具体的线体信息",device.getTrayNo()));
                lineId =lineInfo.getId();
            }
            //获取工艺
            if(cellType==null) {
                CellMainData cellMainData  =  cellMainDataService.selectCellMainById(pltInfo.getCellTypeId());
                cellType =cellMainData.getCellType();
            }
            Result<ProcessFlow> flowResult = processFlowService.findProcessFlowCellType(cellType,Constant.ReTestState.NORMAL.getValue());
            if(!flowResult.isSuccess())
                return ResponseEntity.error(MessageFormat.format("当前系统未找到指定的工序{0}",device.getProcessCode()));
            ProcessFlow processFlow = flowResult.getData();
            InoutFlowBase inoutFlowBase = new InoutFlowBase();
            inoutFlowBase.saveInit();
            inoutFlowBase.setId(BaseUtil.getLongId());
            inoutFlowBase.setActId(actId);
            inoutFlowBase.setTrayId(trayId);
            inoutFlowBase.setProcessCode(device.getProcessCode());
            inoutFlowBase.setTrayNo(device.getTrayNo());
            inoutFlowBase.setRackCode(device.getRackCode());
            inoutFlowBase.setDeviceNo(device.getDeviceNo());
            inoutFlowBase.setIOFlag(device.getIOFlag());
            inoutFlowBase.setInOutTime(device.getInOutTime());
            inoutFlowBase.setFlowVersion(processFlow.getFlowVersion());
            inoutFlowBase.setLineId(lineId);
            inoutFlowBases.add(inoutFlowBase);
        }
        Result<Integer> result = new Result<>(false,null,null);
        switch (processCodes.get(0)){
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
        }
        if(!result.isSuccess())
            return ResponseEntity.error(result.getMessage());

        return ResponseEntity.success(result.getData());
    }
}
