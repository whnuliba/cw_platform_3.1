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
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.entity.ProcessFlowView;
import com.chr.project.square.fms.entity.ProcessInfo;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.fms.service.ProcessInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ClassName CheckPltCellInfo
 * Description 用于WCS通过托盘，电芯，工序校验当前托盘电芯状态
 * Create by 王浩
 * Date 2021/9/9 8:05
 * PCS知道数据 用来过来校验的（除ocv挑选的NG 之外其余机械手拆盘的时候都是调用这个）
 * 1.根据托盘号查询组盘信息（需要存在组盘信息）
 * 2.根据托盘号查询电池信息（需要存在电池信息）
 * 3.根据工序编码，查询当前步骤的工序（需要存在）
 * 4.判断工序是否异常
 * 5.FMS电池数量和设备发送过来的电池数量是否相同（需要相同）
 * 6.检查FMS电池和设备发送过来的电池 条码和通道是否相同（需要相同）
 */
public class CheckPltCellInfoService extends AbstractDeviceParse<PltOutStationCheckDto> {

    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Override
    protected ResponseEntity<Object> execute(PltOutStationCheckDto device) {

        if(device==null || device.getCells()==null || device.getCells().size()==0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty(device.getTrayNo()))
            return ResponseEntity.error("托盘条码为空");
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
        if(allCellDtos == null || allCellDtos.size()==0)
            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：请求电芯明细为空"
                    ,device.getTrayNo()));
        //处理假电芯
        List<BindCellDto> cellDtos = allCellDtos.stream().filter(c-> !Constant.FAKE_CELL_BARCODE.equals(c.getCellBarCode())).collect(Collectors.toList());
        //检查电芯类型
        List<String> cellTypes = list.stream().map(c->c.getCellType()).distinct().collect(Collectors.toList());
        if(cellTypes.size()>1 || cellTypes.size()<1)
            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：电芯类型不唯一"
                    ,device.getTrayNo()));

        List<String> processCodes = list.stream().map(c->c.getProcessCode()).distinct().collect(Collectors.toList());
        if(!processCodes.contains(device.getProcessCode())) {
            //全盘工序异常
            allCellDtos.forEach(c->{
                c.setCellState(Constant.CellStates.PROC_EXP.getValue());
                //cellUploadService.updateProcStateByBarCode(null,c.getCellBarCode(),Constant.CellStates.PROC_EXP.getValue(),processInfo.getId(),null, device.getProcessCode());
            });
            String json = JSON.toJSONString(device);
            return ResponseEntity.success(allCellDtos,ResponseEntity.DataType.JSON);
        }
        //获取流程
        Result<List<ProcessFlowView>> listResult= processFlowService.getProcessFlows(cellTypes.get(0));
        if(!listResult.isSuccess()){
            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：系统不存在当前记录得到工序流程"
                    ,device.getTrayNo(),list.size(),cellDtos.size()));
        }
        List<ProcessFlowView> flowViews = listResult.getData();
        //获取流程索引
        if(cellDtos.size()!=list.size()){
            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：系统记录的电芯数量{1},设备上报的数量{2}不一致"
                    ,device.getTrayNo(),list.size(),cellDtos.size()));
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
        //通道一致性校验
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
            //工序不一致，并且不是复测，工序异常
            if(!cellInfo.getProcessCode().equals(device.getProcessCode())
                    //&& !CellStateUtils.RT.equals(CellStateUtils.getCellStateFirst(cellInfo.getCellState()))
            ){
                bindCellDto.setCellState(Constant.CellStates.PROC_EXP.getValue());
                //int i =  cellUploadService.updateProcStateByBarCode(null,barcode,Constant.CellStates.PROC_EXP.getValue(),cellInfo.getProcessId(),null, null);
            }
            else{
                bindCellDto.setCellState(cellInfo.getCellState());
            }
            bindCellDto.setChannel(cellInfo.getChannel());
            /**
             * 判断是否是拦截的工序
             */
            String stopProcessCode = cellInfo.getStopProcessCode();
            Integer flowSort =null;
             Integer stopFlowSort = null;
            if(StringUtil.isNoneEmpty(stopProcessCode)){
                //若判断的拦截工序不为空，则需要进一步判断当前是否需要拦截出来
              Optional<ProcessFlowView> stopOptional = flowViews.stream().filter(c->stopProcessCode.equals(c.getProcessCode())).findFirst();
              if(stopOptional.isPresent()){
                  ProcessFlowView processFlowView = stopOptional.get();
                  stopFlowSort =processFlowView.getFlowSort();
              }
            //获取当前工序
            String processCode = cellInfo.getProcessCode();
            if(StringUtil.isNoneEmpty(processCode) && cellInfo.getProcessCode().equals(device.getProcessCode())){
                //若判断的拦截工序不为空，则需要进一步判断当前是否需要拦截出来
                Optional<ProcessFlowView> optional = flowViews.stream().filter(c->processCode.equals(c.getProcessCode())).findFirst();
                if(optional.isPresent()){
                    ProcessFlowView processFlowView = optional.get();
                    flowSort = processFlowView.getFlowSort();
                    //判断当前工序是否已经在拦截工序的后面后面，若是直接NG掉
                    if(flowSort!=null &&stopFlowSort !=null && flowSort>=stopFlowSort){
                        bindCellDto.setCellState(Constant.CellStates.FILTER_EXP.getValue());
                        //更新电芯拦截状态
                        //int i =  cellUploadService.updateProcStateByBarCode(null,barcode,Constant.CellStates.FILTER_EXP.getValue(),processFlowView.getProcessId(),null, null);
                    }
                }
            }
          }
            bindCellDtos.add(bindCellDto);
        }
       // device.setCells(bindCellDtos);
        return ResponseEntity.success(bindCellDtos,ResponseEntity.DataType.JSON);
    }
}
