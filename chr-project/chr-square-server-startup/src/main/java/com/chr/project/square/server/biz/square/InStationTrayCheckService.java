package com.chr.project.square.server.biz.square;

import com.chr.common.Constant;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.dto.InStationByTrayCheckDto;
import com.chr.project.square.server.dto.InStationByTrayReturnDto;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ClassName InStationCheckService
 * Description 电芯入站校验
 * Create by 王浩
 * Date 2021/7/5 12:38
 */
public class InStationTrayCheckService extends AbstractDeviceParse<InStationByTrayCheckDto> {
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private PltInfoService pltInfoService;
    @Override
    protected ResponseEntity<Object> execute(InStationByTrayCheckDto device) {
        InStationByTrayReturnDto chargeInStationReturnDto = new InStationByTrayReturnDto();
        chargeInStationReturnDto.setTrayNo(device.getTrayNo());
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
        List<CellUploadView> list = result.getData();
        List<BindCellDto> cellDtos = device.getCells();
        cellDtos = cellDtos.stream().filter(c-> !Constant.FAKE_CELL_BARCODE.equals(c.getCellBarCode())).collect(Collectors.toList());
        //检查电芯类型
        List<String> cellTypes = list.stream().map(c->c.getCellType()).distinct().collect(Collectors.toList());
        if(cellTypes.size()>1 || cellTypes.size()<1)
            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：电芯类型不唯一"
                    ,device.getTrayNo()));

        List<String> processCodes = list.stream().map(c->c.getProcessCode()).distinct().collect(Collectors.toList());
        if(!processCodes.contains(device.getProcessCode()))
            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：全盘工序异常"
                    ,device.getTrayNo()));

        //判断工序是否相同
//        if(!processCodes.get(0).equals(device.getProcessCode()))
//        {
//            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：当前工序不是{1}，系统记录的工序是{2}"
//                    ,device.getTrayNo(),device.getProcessCode(),processCodes.get(0)));
//        }
        if(cellDtos.size()!=list.size()){
            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：系统记录的电芯数量{1},设备上报的数量{2}不一致"
                    ,device.getTrayNo(),list.size(),cellDtos.size()));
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
                return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：系统记录的通道{1}和设备上报的通道{2}不一致"
                        ,device.getTrayNo(),oChannel,nChannel));
            }
            //判断当前是复测还是正常
            if(!cellInfo.getProcessCode().equals(device.getProcessCode())){
                bindCellDto.setCellState(Constant.CellStates.NG.getValue());
            }else{
                bindCellDto.setCellState(cellInfo.getCellState());
            }
            bindCellDto.setChannel(cellInfo.getChannel());
            bindCellDtos.add(bindCellDto);
        }
        //获取工艺流程
        //获取电池型号
        String cellType = list.get(0).getCellType();
        Result<ProcessFlow> result1 = processFlowService.findProcessFlowCellType(cellType,device.getRetest());
        if(!result1.isSuccess())
            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：当前电芯类型{1},流程类型【正常0，复测1】{2}不存在工艺"
                    ,device.getTrayNo(),cellType,device.getRetest()));

        chargeInStationReturnDto.setFlowCode(result1.getData().getFlowCode());
        chargeInStationReturnDto.setCells(bindCellDtos);


        return ResponseEntity.success(chargeInStationReturnDto,ResponseEntity.DataType.JSON);


    }
}
