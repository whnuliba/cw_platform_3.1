package com.chr.project.square.server.controller;

import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.dto.FirstCellUploadDto;
import com.chr.project.square.fms.dto.FirstUploadOrderDto;
import com.chr.project.square.fms.entity.CancelCellFilterInfo;
import com.chr.project.square.server.dto.BomDto;
import com.chr.project.square.server.dto.ProductMainDataDto;
import com.chr.project.square.server.request.DeviceRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ClassName GetMes2FmsModelController
 * Description
 * Create by 王浩
 * Date 2021/9/22 13:34
 */
@RequestMapping("bus/demo")
@RestController
@Api(value = "MES2FMS",tags="MES2FMS(接口只供参数查阅，直接请求无效)")
public class GetMes2FmsModelController {
    //MES对接
    @PostMapping("PRODUCT_MAIN_DATA")
    @ApiOperation(value = "电芯型号下发[PRODUCT_MAIN_DATA]",notes = "电芯型号下发")
    public ResponseEntity PRODUCT_MAIN_DATA(@RequestBody DeviceRequest<ProductMainDataDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("UPLOAD_BOM")
    @ApiOperation(value = "BOM下发[UPLOAD_BOM]",notes = "BOM下发")
    public ResponseEntity UPLOAD_BOM(@RequestBody DeviceRequest<BomDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("UPLOAD_CANCEL_FILTER")
    @ApiOperation(value = "拦截作废取消下发[UPLOAD_CANCEL_FILTER]",notes = "拦截作废取消下发")
    public ResponseEntity UPLOAD_CANCEL_FILTER(@RequestBody DeviceRequest<List<CancelCellFilterInfo>> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("FIRST_UPLOAD_ORDER")
    @ApiOperation(value = "工单下发[FIRST_UPLOAD_ORDER]",notes = "工单下发")
    public ResponseEntity FIRST_UPLOAD_ORDER(@RequestBody DeviceRequest<FirstUploadOrderDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("FIRST_UPLOAD_CELL")
    @ApiOperation(value = "电芯下发[FIRST_UPLOAD_ORDER]",notes = "电芯下发")
    public ResponseEntity FIRST_UPLOAD_CELL(@RequestBody DeviceRequest<List<FirstCellUploadDto>> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
}
