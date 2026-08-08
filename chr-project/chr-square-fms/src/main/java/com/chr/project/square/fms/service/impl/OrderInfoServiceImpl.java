package com.chr.project.square.fms.service.impl;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.CurrentUserHolder;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.dto.ChangeOrderDto;
import com.chr.project.square.fms.dto.FirstUploadOrderDto;
import com.chr.project.square.fms.dto.OrderInfoDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.CellMainDataMapper;
import com.chr.project.square.fms.mapper.LineInfoMapper;
import com.chr.project.square.fms.mapper.OrderInfoMapper;
import com.chr.project.square.fms.service.OperationLogService;
import com.chr.project.square.fms.service.OrderInfoService;
import com.chr.project.square.fms.service.OrderNoGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author mwm
 * @date 2021/6/23 13:19
 * VERSION 1.0
 */
@Service
public class OrderInfoServiceImpl extends BaseLongServiceImpl<OrderInfoMapper, OrderInfo> implements OrderInfoService {
    @Autowired
    private OrderInfoMapper orderInfoMapper;
    @Autowired
    private CellMainDataMapper cellMainDataMapper;
    @Autowired
    private LineInfoMapper lineInfoMapper;
    @Autowired
    private OrderNoGeneratorService orderNoGeneratorService;
    @Autowired
    private OperationLogService operationLogService;

    @Override
    protected OrderInfoMapper mapper() {
        return orderInfoMapper;
    }

    @Override
    protected OrderInfo defaultModel() {
        return new OrderInfo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public int uploadOrder(FirstUploadOrderDto firstUploadOrderDto) {

        //工单时间校验
        if (firstUploadOrderDto.getPlannedStartDate() == null || firstUploadOrderDto.getPlannedCompletionDate() == null)
            throw new BussinessException(ErrorCode.ORDER_DATE_ISNULL);
        long start = firstUploadOrderDto.getPlannedStartDate().getTime();
        long complete = firstUploadOrderDto.getPlannedCompletionDate().getTime();
        if (complete <= start)
            throw new BussinessException(ErrorCode.ORDER_DATE_ERROR);
        //查询线体
        LineInfo lineInfo = lineInfoMapper.selectByLineNo(firstUploadOrderDto.getMfgLineName());
        if (lineInfo == null)
            throw new BussinessException(ErrorCode.ORDER_LINE_NO_ISNULL);
        //查询型号
        CellMainData cellMainData = cellMainDataMapper.selectByCellType(firstUploadOrderDto.getProductName());
        if (cellMainData == null)
            throw new BussinessException(ErrorCode.ORDER_CELL_TYPE_ISNULL);
        //整个工单列表不可有相同的sap单号
        OrderInfo oi = orderInfoMapper.selectByMfgOrderName(firstUploadOrderDto.getMfgOrderName());
        if (oi != null)
            throw new BussinessException(ErrorCode.UDF_CODE_IS_NOT_NULL);
        //工单时间校验，订单类型、时相同禁止创建工单
        List<Integer> currStatus = new ArrayList<>();
        currStatus.add(MyConstant.OrderStates.SUSPEND.getValue());
        currStatus.add(MyConstant.OrderStates.RUNNING.getValue());
        currStatus.add(MyConstant.OrderStates.DOWN.getValue());
        List<OrderInfo> oi1 = orderInfoMapper.queryOrderNoByPlanDate(lineInfo.getId(), firstUploadOrderDto.getPlannedStartDate(), firstUploadOrderDto.getOrderTypeName(), currStatus);
        if (oi1 != null && oi1.size() > 0)
            throw new BussinessException(ErrorCode.UDF_ORDER_IS_NOT_OVER);
        //查看当前是否还有没有结单的工单，若有拒绝写入
//        OrderInfo oi1 =orderInfoMapper.selectByLineIdAndCellType(lineInfo.getId(),cellMainData.getId(), MyConstant.OrderStates.RUNNING.getValue(), firstUploadOrderDto.getOrderTypeName());
//        if(oi1!=null)
//            throw  new BussinessException(ErrorCode.UDF_ORDER_IS_NOT_OVER);
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setCellTypeId(cellMainData.getId());
        orderInfo.setLotNo(firstUploadOrderDto.getLotNo());
        //获取内部工单号
        Result<String> r = orderNoGeneratorService.generatorNo(MyConstant.OrderNoKey.WORK_NO);
        if (!r.isSuccess())
            throw new BussinessException(ErrorCode.ORDER_LINE_NO_ISNULL);
        orderInfo.setOrderNo(r.getData());
        orderInfo.setStatus(MyConstant.OrderStates.DOWN.getValue());
        orderInfo.setLineId(lineInfo.getId());
        orderInfo.setStartTime(firstUploadOrderDto.getPlannedStartDate());
        orderInfo.setStopTime(firstUploadOrderDto.getPlannedCompletionDate());
        orderInfo.setMfgLineName(firstUploadOrderDto.getMfgLineName());
        orderInfo.setFactoryName(firstUploadOrderDto.getFactoryName());
        //外部工单号
        orderInfo.setMfgOrderName(firstUploadOrderDto.getMfgOrderName());
        orderInfo.setOrderStatusName(firstUploadOrderDto.getOrderStatusName());
        orderInfo.setIsSAPSync(firstUploadOrderDto.getIsSAPSync());
        orderInfo.setProductName(firstUploadOrderDto.getProductName());
        orderInfo.setQty(firstUploadOrderDto.getQty());
        orderInfo.setProductRevision(firstUploadOrderDto.getProductRevision());
        orderInfo.setCreateTime(firstUploadOrderDto.getCreateTime());
        orderInfo.setPlannedCompletionDate(firstUploadOrderDto.getPlannedCompletionDate());
        orderInfo.setPlannedStartDate(firstUploadOrderDto.getPlannedStartDate());
        orderInfo.setWorkCenterName(firstUploadOrderDto.getWorkCenterName());
        orderInfo.setUomName(firstUploadOrderDto.getUomName());
        orderInfo.setOrderTypeName(firstUploadOrderDto.getOrderTypeName());
        return super.save(orderInfo);
    }

    @Override
    public Page<OrderInfoDto> getOrders(Page<OrderInfoDto> page) {
        if (page.getRequestData() == null)
            page.setRequestData(new OrderInfoDto());
        List<OrderInfoDto> lst = mapper().getOrders(page);
        int count = mapper().getOrderTotal(page);
        return Page.getPage(lst, count);
    }

    @Override
    public OrderInfo selectByOrderNo(String orderNo) {
        return orderInfoMapper.selectByOrderNo(orderNo);
    }

    @Override
    public OrderInfo selectByMfgOrderName(String mfgOrderName) {
        return orderInfoMapper.selectByMfgOrderName(mfgOrderName);
    }

    @Override
    public List<OrderInfo> queryAlreadyCompleteByCurrTime(Date currTime, Integer status) {
        return orderInfoMapper.queryAlreadyCompleteByCurrTime(currTime, status);
    }

    @Override
    public Result updateStatus(Long id, Integer status, Integer state) {
        orderInfoMapper.updateStatus(status, id, state);
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public Result batchUpdateStatus(List<Long> list, Integer status, Integer state) {
        int i = orderInfoMapper.batchUpdateStatus(list, status, state);
        if (i <= 0) throw new BussinessException("工单状态更新失败");
        return Result.ok(true);
    }

    @Override
    public Result forceCompleteOrder(Long id) {
        List<Integer> currStatus = new ArrayList<>();
        currStatus.add(MyConstant.OrderStates.SUSPEND.getValue());
        currStatus.add(MyConstant.OrderStates.RUNNING.getValue());
        int i = orderInfoMapper.forceCompleteOrder(MyConstant.OrderStates.COMPLETE.getValue(), id, currStatus);
        if (i <= 0) throw new BussinessException("工单状态更新失败");
        //记录操作日志
        Object userObj = CurrentUserHolder.getCurrentUser();
        String modifyUser = "DEV";
        if (userObj != null)
            modifyUser = userObj.toString();
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setCreateUser(modifyUser);
        operationLogWithBLOBs.setOriginalMsg(id+"");
        operationLogWithBLOBs.setBizName("强制结单");
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogService.save(operationLogWithBLOBs);
        return Result.ok(true);
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int changeOrder(ChangeOrderDto changeOrderDto) {
        if (null == changeOrderDto.getPlannedCompletionDate()
                && null == changeOrderDto.getPlannedStartDate()
                && null == changeOrderDto.getQty()
                && null == changeOrderDto.getQty())
            throw new BussinessException("传入参数不能全为空");
        if (!StringUtil.isNoneEmpty(changeOrderDto.getMfgOrderName())
                || !StringUtil.isNoneEmpty(changeOrderDto.getMfgLineName())) {
            throw new BussinessException("外部编码和线体编号不能为空");
        }
        if (null != changeOrderDto.getQty() && changeOrderDto.getQty() <= 0)
            throw new BussinessException("数量不能小于0");
        OrderInfo orderInfo = orderInfoMapper.selectByMfgOrderName(changeOrderDto.getMfgOrderName());
        if (orderInfo == null)
            throw new BussinessException("当前工单不存在" + changeOrderDto.getMfgOrderName());
        if (null != changeOrderDto.getQty() && null != orderInfo.getReportQty() && changeOrderDto.getQty() <= orderInfo.getReportQty())
            throw new BussinessException("当前工单变更的数量小于实际已报工的数量，不可更改" + changeOrderDto.getMfgOrderName());
        List<Integer> status = new ArrayList<Integer>() {
            {
                this.add(MyConstant.OrderStates.DOWN.getValue());
                this.add(MyConstant.OrderStates.RUNNING.getValue());
            }
        };
        if(!status.contains(orderInfo.getStatus()))
            throw new BussinessException("当前工单不是运行中的工单或未激活的工单，不可更改" + changeOrderDto.getMfgOrderName());
        //记录操作日志
        Object userObj = CurrentUserHolder.getCurrentUser();
        String modifyUser = "MES";
        if (userObj != null)
            modifyUser = userObj.toString();
        if(!StringUtil.isNoneEmpty(changeOrderDto.getModifyUser()))
            changeOrderDto.setModifyUser(modifyUser);
        int i =orderInfoMapper.changeOrder(changeOrderDto);
        if(i<=0)
            throw new BussinessException("工单变更失败");
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setCreateUser(modifyUser);
        operationLogWithBLOBs.setOriginalMsg(JSON.toJSONString(orderInfo));
        operationLogWithBLOBs.setTargetMsg(JSON.toJSONString(changeOrderDto));
        operationLogWithBLOBs.setBizName("强制结单");
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogService.save(operationLogWithBLOBs);
        return i;
    }

}
