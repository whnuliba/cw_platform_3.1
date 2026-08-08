package com.chr.project.square.server.biz.square;

import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.dto.ChangeOrderDto;
import com.chr.project.square.fms.service.OrderInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Class UpdateOrderInfoService
 * @author: wanghao
 * @Date:2021/12/13 8:37
 * @Version 1.0
 */
public class UpdateOrderInfoService extends AbstractDeviceParse<ChangeOrderDto> {
    @Autowired
    private OrderInfoService orderInfoService;
    @Override
    protected ResponseEntity<Object> execute(ChangeOrderDto device) {
        return ResponseEntity.success(orderInfoService.changeOrder(device));
    }
}
