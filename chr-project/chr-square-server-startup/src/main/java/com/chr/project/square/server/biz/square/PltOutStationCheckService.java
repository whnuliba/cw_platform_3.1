package com.chr.project.square.server.biz.square;

import com.alibaba.fastjson.JSON;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.dto.PltOutStationCheckDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.fms.service.ProcessInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ClassName PltOutStationCheckService
 * Description 托盘出库出站校验
 *           //工序校验
 *           //通道校验
 *           //电芯数量校验
 *           //电芯状态校验
 * Create by 王浩
 * Date 2021/9/7 16:29
 * WCS在静置时间到了，调用该接口过站 注：只要有一个电池满足 就更新工序
 * 1.根据托盘号查询组盘信息（需要存在）
 * 2.根据托盘号查询电池信息（需要存在）
 * 3.根据工序编码查询工序（需要存在）
 * 4.根据设备所有电池条码查询电池信息，判断是否存在多种电芯类型（只能一种）
 * 5.判断工序是否异常
 * 6.FMS电池数量和设备发送过来的电池数量是否相同（需要相同）
 * 7.根据当前工序查询出下个工序（需要存在）
 * 8.检查FMS电池和设备发送过来的电池 条码和通道是否相同（需要相同）
 * 9.更新工序
 *
 */
public class PltOutStationCheckService extends AbstractDeviceParse<PltOutStationCheckDto> {

    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Autowired
    private PlatformTransactionManager platformTransactionManager;
    @Autowired
    private TransactionDefinition transactionDefinition;
    @Override
    protected ResponseEntity<Object> execute(PltOutStationCheckDto device) {
        if(device==null || device.getCells()==null || device.getCells().size()==0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty(device.getDeviceNo()))
            return ResponseEntity.error("设备编码为空");
        if(!StringUtil.isNoneEmpty(device.getRackCode()))
            return ResponseEntity.error("货架号为空");
        if(!StringUtil.isNoneEmpty(device.getTrayNo()))
            return ResponseEntity.error("托盘条码为空");
        if(device.getTime()<=0)
            return ResponseEntity.error("静置时间小于或者等于0");
        if(!StringUtil.isNoneEmpty(device.getProcessCode()))
            return ResponseEntity.error("工序不能为空");
        //是否需要判断时间，满足时间方形不满足NG
        //判断是否有组盘信息
        PltInfo pltInfo = pltInfoService.selectByTrayNo(device.getTrayNo());
        if(pltInfo==null)
            return ResponseEntity.error(MessageFormat.format("查询到当前托盘{0}的没有找到组盘信息",device.getTrayNo()));
        //电芯校验,状态校验
        Result<List<CellUploadView>> result = cellUploadService.wcsRequestSplit(device.getTrayNo());
        if(!result.isSuccess())
        {
            return ResponseEntity.error(MessageFormat.format("查询到当前托盘{0}的数据为空",device.getTrayNo()));
        }
        //获取当前工序
        ProcessInfo processInfo =processInfoService.selectByProcessCode(device.getProcessCode());
        if(processInfo==null)
            return ResponseEntity.error(MessageFormat.format("工序{0}在当前系统不存在",device.getProcessCode()));
        List<CellUploadView> list = result.getData();
        List<BindCellDto> allCellDtos = device.getCells();
        //处理假电芯
        List<BindCellDto>  cellDtos = allCellDtos.stream().filter(c-> !Constant.FAKE_CELL_BARCODE.equals(c.getCellBarCode())).collect(Collectors.toList());
        if(allCellDtos == null || allCellDtos.size()==0)
            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：请求电芯明细为空"
                    ,device.getTrayNo()));
        //检查电芯类型
        List<String> cellTypes = list.stream().map(c->c.getCellType()).distinct().collect(Collectors.toList());
        if(cellTypes.size()>1 || cellTypes.size()<1)
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：电芯类型不唯一"
                    ,device.getTrayNo(),device.getRackCode()));

        List<String> processCodes = list.stream().map(c->c.getProcessCode()).distinct().collect(Collectors.toList());
        if(!processCodes.contains(device.getProcessCode())){
            //全盘工序异常
            allCellDtos.forEach(c->c.setCellState(Constant.CellStates.NG.getValue()));
            String json = JSON.toJSONString(device);
            return ResponseEntity.success(json);
        }
         /*
        if(processCodes.size()>1 || processCodes.size()<1)
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：工序不唯一"
                    ,device.getTrayNo(),device.getRackCode()));


        //判断工序是否相同
        if(!processCodes.get(0).equals(device.getProcessCode()))
        {
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：当前工序不是{2}，系统记录的工序是{3}"
                    ,device.getTrayNo(),device.getRackCode(),device.getProcessCode(),processCodes.get(0)));
        }
        */
        if(cellDtos.size()!=list.size()){
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：系统记录的电芯数量{2},设备上报的数量{3}不一致"
                    ,device.getTrayNo(),device.getRackCode(),list.size(),cellDtos.size()));
        }
        Map<String,CellUploadView> oMap = list.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode, c->{
            return c;
        }));
        //过滤假电芯条码
        Map<String,BindCellDto> nMap = cellDtos.stream().collect(Collectors.toMap(BindCellDto::getCellBarCode,c->{
            return c;
        }));
        List<String> barcodeList = cellDtos.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        List<BindCellDto> bindCellDtos = new ArrayList<>();

        //判断是否可以出站
        boolean isOutStation = false;
        //获取工艺流程
        //获取电池型号
        String cellType = list.get(0).getCellType();
        //获取到下一个工序
        Result<ProcessFlowView>   viewResult= processFlowService.getNextProcess(cellType,device.getProcessCode());
        if(!viewResult.isSuccess())
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：当前电芯类型{2},流程类型工序不存在工艺"
                    ,device.getTrayNo(),device.getRackCode(),cellType));
        ProcessFlowView processFlowView = viewResult.getData();
        TransactionStatus transactionStatus = platformTransactionManager.getTransaction(transactionDefinition);
        //通道一致性校验
        boolean isNg = false;
        for(String barcode :barcodeList){
            Integer oChannel= null;
            Integer nChannel = null;
            BindCellDto bindCellDto = new BindCellDto();
            bindCellDto.setCellBarCode(barcode);
            CellUploadView cellInfo =  oMap.get(barcode);
            BindCellDto mybind = nMap.get(barcode);

            if(oMap.containsKey(barcode)){
                oChannel =  cellInfo.getChannel();
            }
            if(nMap.containsKey(barcode)){
                nChannel =  nMap.get(barcode).getChannel();
            }
            if(oChannel==null || nChannel==null && oChannel!=nChannel){
                return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：系统记录的通道{2}和设备上报的通道{3}不一致"
                        ,device.getTrayNo(),device.getRackCode(),oChannel,nChannel));
            }
            //只要有一个电芯个FMS一样 允许过站，并且更新电芯当前工序
            if(CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellInfo.getCellState())) && cellInfo.getProcessCode().equals(device.getProcessCode())){
                int i = cellUploadService.updateProcStateByBarCode(processFlowView.getProcessId(),barcode,null,processInfo.getId(),null,null);
                if(i<=0)
                {
                    platformTransactionManager.rollback(transactionStatus);
                    return ResponseEntity.error(MessageFormat.format("条码{0}更新工序时失败",barcode));
                }
            }
            if((CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellInfo.getCellState())) /*||  CellStateUtils.RT.equals(CellStateUtils.getCellStateFirst(cellInfo.getCellState()))*/)
                       && cellInfo.getProcessCode().equals(device.getProcessCode()))
            {
                isNg = true;
            }
            bindCellDto.setCellState(cellInfo.getCellState());
            bindCellDto.setChannel(cellInfo.getChannel());
            bindCellDtos.add(bindCellDto);
        }
        device.setCells(bindCellDtos);
        platformTransactionManager.commit(transactionStatus);
        if(isNg){
           return ResponseEntity.success(device,ResponseEntity.DataType.JSON);
        }
        return ResponseEntity.error("当前托盘全盘NG，需要人工干预");
    }
}
