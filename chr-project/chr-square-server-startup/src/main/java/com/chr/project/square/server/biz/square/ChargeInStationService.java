package com.chr.project.square.server.biz.square;

import com.alibaba.fastjson.JSON;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.dto.ChargeInStationDto;
import com.chr.project.square.fms.dto.ChargeInStationReturnDto;
import com.chr.project.square.fms.entity.*;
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
 * ClassName ChargeResultInStationService
 * Description 化成进站
 * Create by 王浩
 * Date 2021/9/6 10:51
 * 1.根据托盘号查询组盘信息（需要存在组盘信息）
 * 2.根据托盘号查询电池信息（需要存在电池信息）
 * 3.检查电芯类型（需要只有一种）
 * 4.检查工序编码（需要只有一种）
 * 5.判断工序和设备发过来的工序是否相同（需要相同）
 * 6.FMS电池数量和设备发送过来的电池数量是否相同（需要相同）
 * 7.检查FMS电池和设备发送过来的电池 条码和通道是否相同（需要相同）
 * 8.
 * 9.根据电芯类型和是否复测查询到工艺流程（需要存在）
 */
public class ChargeInStationService extends AbstractDeviceParse<ChargeInStationDto> {
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Override
    protected ResponseEntity<Object> execute(ChargeInStationDto device) {

        if(device==null || device.getCells()==null || device.getCells().size()==0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(device.getRetest()==null || !StringUtil.isNoneEmpty(device.getProcessCode()))
            return ResponseEntity.error("不明确当前入站申请是复测还是正常流程");
        if(!StringUtil.isNoneEmpty(device.getTrayNo()))
            return ResponseEntity.error("托盘编码不能为空");
        //若是复测流程，需要先变更电芯状态为复测
        //电芯校验,状态校验
        //判断是否有组盘信息
        PltInfo pltInfo = pltInfoService.selectByTrayNo(device.getTrayNo());
        if(pltInfo==null)
            return ResponseEntity.error(MessageFormat.format("查询到当前托盘{0}的没有找到组盘信息",device.getTrayNo()));

        List<String> cellBarCodeDve =  device.getCells().stream().map(c->c.getCellBarCode()).collect(Collectors.toList());

        if(device.getRetest()== Constant.ReTestState.RETEST.getValue()){
            Result<List<CellUploadView>> result = cellUploadService.wcsRequestSplit(device.getTrayNo());
            if(!result.isSuccess())
            {
                return ResponseEntity.error(MessageFormat.format("查询到当前托盘{0}的数据为空",device.getTrayNo()));
            }
            List<CellUploadView> list = result.getData();

            ProcessInfo processInfo =   processInfoService.selectByProcessCode(device.getProcessCode());
            if(processInfo==null)
                return ResponseEntity.error("当前复测工序不存在");
            //获取电芯状态,注意，复测的电芯状态必须全部一样，否则无法复测
            List<String> processIdList = list.stream().map(c->c.getProcessId()).distinct().collect(Collectors.toList());
             if(processIdList.size()>1 ||processIdList.size()==0)
                 return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，不能做复测，原因，整个托盘的工序不唯一"
                         ,device.getTrayNo(),device.getBoxCode(),list.size()));
          if(!processIdList.get(0).equals(processInfo.getId())){
              try{
                  cellUploadService.updateProcessIdByTrayId(processInfo.getId(),pltInfo.getTrayId(),processIdList.get(0));
              }catch (Exception ex){
                  String msg ="托盘"+device.getTrayNo()+"复测失败："+ex.getMessage();
                  LogUtils.getInstance(this.getClass()).error(msg);
                  return ResponseEntity.error(msg);
              }
          }
        }
        //再次获取电芯
        Result<List<CellUploadView>> result = cellUploadService.wcsRequestSplit(device.getTrayNo());
        if(!result.isSuccess())
        {
            return ResponseEntity.error(MessageFormat.format("查询到当前托盘{0}的数据为空",device.getTrayNo()));
        }
        List<CellUploadView> list = result.getData();

        ChargeInStationReturnDto chargeInStationReturnDto = new ChargeInStationReturnDto();
        chargeInStationReturnDto.setTrayNo(device.getTrayNo());
              List<BindCellDto> cellDtos = device.getCells();
        cellDtos = cellDtos.stream().filter(c-> !Constant.FAKE_CELL_BARCODE.equals(c.getCellBarCode())).collect(Collectors.toList());
        //检查电芯类型
        List<String> cellTypes = list.stream().map(c->c.getCellType()).distinct().collect(Collectors.toList());
        if(cellTypes.size()>1 || cellTypes.size()<1)
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：电芯类型不唯一"
                    ,device.getTrayNo(),device.getBoxCode()));

        List<String> processCodes = list.stream().map(c->c.getProcessCode()).distinct().collect(Collectors.toList());
//        if(processCodes.size()>1 || processCodes.size()<1)
//            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：工序不唯一"
//                    ,device.getTrayNo(),device.getBoxCode()));
        if(!processCodes.contains(device.getProcessCode())){
            //全盘工序异常
            return ResponseEntity.error(MessageFormat.format("当前托盘{0}全盘不是该工序{1}状态，请检查",device.getTrayNo(),device.getProcessCode()));
        }
        //判断工序是否相同
        /** 可以做入站，工艺不一样
        if(!processCodes.get(0).equals(device.getProcessCode()))
        {
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：当前工序不是{2}，系统记录的工序是{3}"
                    ,device.getTrayNo(),device.getBoxCode(),device.getProcessCode(),processCodes.get(0)));
        }
        **/
        if(cellDtos.size()!=list.size()){
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：系统记录的电芯数量{2},设备上报的数量{3}不一致"
                    ,device.getTrayNo(),device.getBoxCode(),list.size(),cellDtos.size()));
        }
        Map<String,CellUploadView> oMap = list.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode,c->{
            return c;
        }));
        //过滤假电芯条码
        Map<String,BindCellDto> nMap = cellDtos.stream().collect(Collectors.toMap(BindCellDto::getCellBarCode,c->{
            return c;
        }));
        List<String> barcodeList = cellDtos.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        List<BindCellDto> bindCellDtos = new ArrayList<>();

        //获取流程
        Result<List<ProcessFlowView>> listResult= processFlowService.getProcessFlows(list.get(0).getCellTypeId());
        if(!listResult.isSuccess()){
            return ResponseEntity.error(MessageFormat.format("当前电芯{0}数据状态存在异常，原因：系统不存在当前记录得到工序流程"
                    ,list.get(0).getCellBarCode()));
        }
        List<ProcessFlowView> flowViews = listResult.getData();
        //通道一致性校验
        for(String barcode :barcodeList){
            Integer oChannel= null;
            Integer nChannel = null;
            BindCellDto bindCellDto = new BindCellDto();
            bindCellDto.setCellBarCode(barcode);
            CellUploadView cellInfo =  oMap.get(barcode);
           if(oMap.containsKey(barcode)){
               oChannel =  cellInfo.getChannel();
           }
            if(nMap.containsKey(barcode)){
                nChannel =  nMap.get(barcode).getChannel();
            }
           if(oChannel==null || nChannel==null && oChannel!=nChannel){
               return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：系统记录的通道{2}和设备上报的通道{3}不一致"
                       ,device.getTrayNo(),device.getBoxCode(),oChannel,nChannel));
           }
            //判断当前是复测还是正常
            if(!cellInfo.getProcessCode().equals(device.getProcessCode())){
                bindCellDto.setCellState(Constant.CellStates.NG.getValue());
            }else{
                bindCellDto.setCellState(cellInfo.getCellState());
            }
            Optional<ProcessFlowView> optional = flowViews.stream().filter(c->device.getProcessCode().equals(c.getProcessCode())).findFirst();
            if(!optional.isPresent()){
                return ResponseEntity.error(MessageFormat.format("当前电芯{0}数据状态存在异常，原因：系统不存在当前记录得到工序流程"
                        ,barcode));
            }
            ProcessFlowView processFlowView = optional.get();
            //判断电芯是否已经被拦截，若已经被拦截需要NG掉
            if(StringUtil.isNoneEmpty(cellInfo.getStopProcessCode())){
                {
                    Optional<ProcessFlowView> optionalStop = flowViews.stream().filter(c->cellInfo.getStopProcessCode().equals(c.getProcessCode())).findFirst();
                    if(optionalStop.isPresent()){
                        ProcessFlowView processFlowViewStop = optionalStop.get();
                        if(processFlowViewStop.getFlowSort()<=processFlowView.getFlowSort())
                            bindCellDto.setCellState(Constant.CellStates.NG.getValue());
                    }
                }
            }

            bindCellDto.setChannel(cellInfo.getChannel());
            bindCellDtos.add(bindCellDto);
        }
        //获取工艺流程
        //获取电池型号
        String cellType = list.get(0).getCellType();
        Result<ProcessFlow> result1 = processFlowService.findProcessFlowCellType(cellType,device.getRetest());
        if(!result1.isSuccess())
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：当前电芯类型{2},流程类型【正常0，复测1】{3}不存在工艺"
                    ,device.getTrayNo(),device.getBoxCode(),cellType,device.getRetest()));

        chargeInStationReturnDto.setFlowCode(result1.getData().getFlowCode());
        chargeInStationReturnDto.setCells(bindCellDtos);
        //通道校验
        //记录入栈时间
        //工序校验

        return ResponseEntity.success(chargeInStationReturnDto,ResponseEntity.DataType.JSON);

    }
}
