package com.chr.project.square.server.controller;

import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.dto.ChargeInStationDto;
import com.chr.project.square.fms.dto.upload.*;
import com.chr.project.square.server.request.DeviceRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName GetMes2FmsModelController
 * Description
 * Create by 王浩
 * Date 2021/9/22 13:34
 */
@RequestMapping("bus/demo")
@RestController
@Api(value = "CC2FMS",tags="CC2FMS(接口只供参数查阅，直接请求无效)")
public class GetCC2FmsModelController {
    //MES对接
    @PostMapping("CHARGE_RESULT")
    @ApiOperation(value = "负压化成[CHARGE_RESULT]",notes = "负压化成")
    public ResponseEntity CHARGE_RESULT(@RequestBody DeviceRequest<UploadChargeResultDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("POINTS_FOR_RESULT")
    @ApiOperation(value = "分容[POINTS_FOR_RESULT]",notes = "分容")
    public ResponseEntity POINTS_FOR_RESULT(@RequestBody DeviceRequest<UploadPointsForResultDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("SOC_RESULT")
    @ApiOperation(value = "调SOC[SOC_RESULT]",notes = "调SOC")
    public ResponseEntity SOC_RESULT(@RequestBody DeviceRequest<UploadSOCResultDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("SUP_ELE_RESULT")
    @ApiOperation(value = "补电[SUP_ELE_RESULT]",notes = "补电")
    public ResponseEntity SUP_ELE_RESULT(@RequestBody DeviceRequest<UploadSupEleResultDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("OCV1_RESULT")
    @ApiOperation(value = "OCV1[OCV1_RESULT]",notes = "OCV1")
    public ResponseEntity OCV1_RESULT(@RequestBody DeviceRequest<UploadOCV1ResultDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("OCV2_RESULT")
    @ApiOperation(value = "OCV2[OCV2_RESULT]",notes = "OCV2")
    public ResponseEntity OCV2_RESULT(@RequestBody DeviceRequest<UploadOCV2ResultDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("OCV3_RESULT")
    @ApiOperation(value = "OCV3[OCV3_RESULT]",notes = "OCV3")
    public ResponseEntity OCV3_RESULT(@RequestBody DeviceRequest<UploadOCV3ResultDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("DCIR_RESULT")
    @ApiOperation(value = "DCIR[DCIR_RESULT]",notes = "DCIR")
    public ResponseEntity DCIR_RESULT(@RequestBody DeviceRequest<UploadDCIRResultDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("CHARGE_IN_CHECK")
    @ApiOperation(value = "充放电入站检验[CHARGE_IN_CHECK]",notes = "充放电入站检验")
    public ResponseEntity CHARGE_IN_CHECK(@RequestBody DeviceRequest<ChargeInStationDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
}
