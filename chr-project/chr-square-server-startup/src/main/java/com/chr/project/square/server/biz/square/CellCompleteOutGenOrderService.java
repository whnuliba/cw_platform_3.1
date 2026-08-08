package com.chr.project.square.server.biz.square;

import com.chr.base.BaseUtil;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.dto.PltOutStationCheckDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.LineInfoMapper;
import com.chr.project.square.fms.mapper.OrderInfoMapper;
import com.chr.project.square.fms.service.CellCompleteProductOrderService;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.fms.service.ProcessInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: some desc
 * @className CellCompleteOutGenOrderService
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2021/11/18 13:45
 */
public class CellCompleteOutGenOrderService extends AbstractDeviceParse<PltOutStationCheckDto> {
    private final static String PROCESS_CODE = "G7016";
    @Autowired
    private OrderInfoMapper orderInfoMapper;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private LineInfoMapper lineInfoMapper;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private CellCompleteProductOrderService cellCompleteProductOrderService;
    private ProcessInfoService processInfoService;
    @Autowired
    private PlatformTransactionManager platformTransactionManager;
    @Autowired
    private TransactionDefinition transactionDefinition;
    @Override
    protected ResponseEntity<Object> execute(PltOutStationCheckDto device) {
        if(device==null || device.getCells()==null|| device.getCells().size()==0)
            return ResponseEntity.error("传入参数为空");
        List<String> barcodes = new ArrayList<>();
        List<BindCellDto> myCells = new ArrayList<>();
        for(BindCellDto cellDto : device.getCells()){
            if("#".equals(cellDto.getCellBarCode()))
                continue;
            if(!StringUtil.isNoneEmpty(cellDto.getCellBarCode()))
                return ResponseEntity.error("存在为空的电芯条码");
            barcodes.add(cellDto.getCellBarCode());
            myCells.add(cellDto);
        }

        Map<String,Integer> deviceMap =myCells.stream().collect(Collectors.toMap(BindCellDto::getCellBarCode,BindCellDto::getChannel));

        if(!PROCESS_CODE.equals(device.getProcessCode()))
            return  ResponseEntity.error("当前工序不是报工工序");
        if(barcodes.size()==0)
            return ResponseEntity.error("无有效条码");
        //判断电芯是否已经做个出库
        int count  =cellCompleteProductOrderService.selectCountByCellList(barcodes);
        if(count>0)
            return ResponseEntity.success(count);
        List<CellUploadView> cellUploadViews =  cellUploadService.selectByCellList(barcodes);
        List<String> lineNos =  cellUploadViews.stream().map(c->c.getLineNo()).distinct().collect(Collectors.toList());
        if(lineNos.size()!=1)
            return ResponseEntity.error("存在多条路线");

        List<String> celltypes =  cellUploadViews.stream().map(c->c.getCellType()).distinct().collect(Collectors.toList());
        if(celltypes.size()!=1)
            return ResponseEntity.error("当前托盘存在多个电芯型号");
        List<String> processCodes =  cellUploadViews.stream().map(c->c.getProcessCode()).distinct().collect(Collectors.toList());
        Map<String,Integer> cellMap =cellUploadViews.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getChannel));
        //查询线体
        String lineNo = lineNos.get(0);
        if(!StringUtil.isNoneEmpty(lineNo))
            return ResponseEntity.error("线体不存在");

        String cellType = cellUploadViews.get(0).getCellType();
        //获取到下一个工序
        Result<ProcessFlowView> viewResult= processFlowService.getNextProcess(cellType,PROCESS_CODE);
        if(!viewResult.isSuccess())
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：当前电芯类型{2},流程类型工序不存在工艺"
                    ,device.getTrayNo(),device.getRackCode(),cellType));
        ProcessFlowView processFlowView = viewResult.getData();

        String currProcessCode = processFlowView.getProcessCode();
        if(!StringUtil.isNoneEmpty(currProcessCode) || !processCodes.contains(currProcessCode))
            return ResponseEntity.error("工序编码错误，或当前托盘不是可出库的工序，工单无法建账");

        String myLine = lineNo.replace("Formation","Packing");//化成段转包装段
        LineInfo lineInfo = lineInfoMapper.selectByLineNo(myLine);
        if (lineInfo == null)
            throw new BussinessException(ErrorCode.ORDER_LINE_NO_ISNULL);
//        OrderInfo orderInfo= orderInfoMapper.selectByLineIdAndStatus(lineInfo.getId(),MyConstant.OrderStates.RUNNING.getValue(),MyConstant.OrderTypeName.Z002.getValue());
//        if(orderInfo==null)
//            throw new BussinessException(ErrorCode.ORDER_ISNULL);
        Long lineId =lineInfo.getId(); //lineIds.get(0);
        List<Integer> currStatus =new ArrayList<>();
        currStatus.add(MyConstant.OrderStates.DOWN.getValue());
        currStatus.add(MyConstant.OrderStates.RUNNING.getValue());
        OrderInfo orderInfo = orderInfoMapper.queryOrderNoByCurrTime(lineId, new Date(), MyConstant.OrderTypeName.Z001.getValue(),currStatus);
        if (orderInfo == null)
            return  ResponseEntity.error("当前不存在出库工单");
        //判断数量
        int qtyRecord = (orderInfo.getReportQty() == null ? 0 : orderInfo.getReportQty());
        //int allQty = barcodes.size() + qtyRecord;
        int allQty = 1 + qtyRecord;//允许工单溢出
        if (orderInfo.getQty() == null)
            throw new BussinessException(ErrorCode.ORDER_QTY_ISNULL);
        if (allQty > orderInfo.getQty().intValue())
            throw new BussinessException(ErrorCode.ORDER_REPORTQTY_ISMAX);
        int currState = MyConstant.OrderStates.RUNNING.getValue();
        //出库结单
        if (allQty == orderInfo.getQty().intValue()) {
            int n = orderInfoMapper.updateStatus(MyConstant.OrderStates.COMPLETE.getValue(), orderInfo.getId(), MyConstant.OrderStates.RUNNING.getValue());
            if (n <= 0)
                throw new BussinessException(MessageFormat.format("工单{0}结单失败", orderInfo.getMfgOrderName()));
            currState = MyConstant.OrderStates.COMPLETE.getValue();
        }
        //自动激活工单
        if (qtyRecord == 0) {
            int n = orderInfoMapper.updateStatus(MyConstant.OrderStates.RUNNING.getValue(), orderInfo.getId(), MyConstant.OrderStates.DOWN.getValue());
            if (n <= 0)
                throw new BussinessException(MessageFormat.format("工单{0}激活失败", orderInfo.getMfgOrderName()));
        }
        List<CellCompleteProductOrder> list = new ArrayList<>();
        for(CellUploadView c : cellUploadViews){
            CellCompleteProductOrder cellCompleteProductOrder = new CellCompleteProductOrder();
            //若存在WCS上报的托盘通道不一致，禁止过账
            if(!deviceMap.containsKey(c.getCellBarCode()))
               return ResponseEntity.error("WCS上报的托盘和系统记录的账实不一致,电芯"+c.getCellBarCode()+"在当前托盘不存在");
            Integer  devChannel = deviceMap.get(c.getCellBarCode());
            if(c.getChannel()==null || c.getChannel()==0 || devChannel==null || devChannel==0
            || !c.getChannel().equals(devChannel))
                return ResponseEntity.error("通道不匹配为,系统记录的通道是"+c.getChannel()+"WCS记录的通道是"+devChannel);
            if(CellStateUtils.NG.equals(CellStateUtils.getCellStateFirst(c.getCellState())))
                continue;
            cellCompleteProductOrder.saveInit();
            cellCompleteProductOrder.setId(BaseUtil.getUUID());
            cellCompleteProductOrder.setCellBarCode(c.getCellBarCode());
            cellCompleteProductOrder.setExtOrderNo(c.getOrderNo());
            cellCompleteProductOrder.setOrderNo(orderInfo.getOrderNo());
            cellCompleteProductOrder.setSapNo(orderInfo.getMfgOrderName());
            cellCompleteProductOrder.setOutTime(new Date());
            cellCompleteProductOrder.setChannel(c.getChannel());
            cellCompleteProductOrder.setRackCode(device.getDeviceNo());
            cellCompleteProductOrder.setLineId(lineInfo.getId());
            cellCompleteProductOrder.setTrayNo(device.getTrayNo());
            cellCompleteProductOrder.setCreateUser("WCS");
            list.add(cellCompleteProductOrder);

        }
        if(list.size()>0){
            TransactionStatus transactionStatus = platformTransactionManager.getTransaction(transactionDefinition);
            int i= 0;
            try {
                i = cellCompleteProductOrderService.batchInsert(list);
                if(i<list.size()){
                    platformTransactionManager.rollback(transactionStatus);
                    return ResponseEntity.error("创建出库单电芯数据出错" + orderInfo.getOrderNo());
                }
                //跟新工单数量，已经接收的电芯数量
                i = orderInfoMapper.updateReportQty(barcodes.size(), orderInfo.getId(), currState);
                if (i <= 0){
                    platformTransactionManager.rollback(transactionStatus);
                    return ResponseEntity.error("工单接收电芯数量更新错误数量" + orderInfo.getOrderNo());
                }
                platformTransactionManager.commit(transactionStatus);
            } catch (Exception exception) {
                exception.printStackTrace();
                platformTransactionManager.rollback(transactionStatus);
            }
        }
        return ResponseEntity.success("ok");
    }
}
