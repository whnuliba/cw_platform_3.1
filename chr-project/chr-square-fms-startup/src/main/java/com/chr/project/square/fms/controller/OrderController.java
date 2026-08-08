package com.chr.project.square.fms.controller;


import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.OrderInfoDto;
import com.chr.project.square.fms.entity.OrderInfo;
import com.chr.project.square.fms.service.OrderInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
/**
 * @author mwm
 * @date 2021/6/23 13:15
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_ORDER_ROOT)
public class OrderController extends BaseLongController<OrderInfoService, OrderInfo>
{
    @Autowired
    private OrderInfoService orderInfoService;
    @Override
    protected OrderInfoService service() {
        return orderInfoService;
    }
    @PostMapping(FmsUrlConstant.FMS_URL_ORDER_ROOT_GET_ORDERS)
    public ResponseEntity<OrderInfoDto> getOrders(@RequestBody Page<OrderInfoDto> data){
        return ResponseEntity.success(orderInfoService.getOrders(data));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_ORDER_ROOT_FORCE_COMPLETE)
    public ResponseEntity forceCompleteOrder(@RequestBody Request<Long> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        Result result =orderInfoService.forceCompleteOrder(data.getData());
        if(result.isSuccess())
            return ResponseEntity.success();
        return ResponseEntity.error(result.getMessage());
    }
}
