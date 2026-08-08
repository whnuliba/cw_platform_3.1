package com.chr.project.square.fms.controller;


import com.chr.base.UrlConstant;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.CellCompleteProductOrderDto;
import com.chr.project.square.fms.entity.CellCompleteProductOrder;
import com.chr.project.square.fms.service.CellCompleteProductOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_CELL_COMPLETE_PRODUCT_ORDER_ROOT)
public class CellCompleteProductOrderController{

    @Autowired
    private CellCompleteProductOrderService cellCompleteProductOrderService;

    @PostMapping(UrlConstant.Route.ROUTE_LIST)
    public ResponseEntity<Page> list(@RequestBody Page<CellCompleteProductOrderDto> data){
        return ResponseEntity.success(cellCompleteProductOrderService.getPages(data));
    }

}
