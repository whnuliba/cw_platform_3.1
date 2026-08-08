package com.chr.project.square.server.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.dto.PltOutStationCheckDto;
import com.chr.project.square.fms.dto.RequestProcessDto;
import com.chr.project.square.fms.dto.SplitPltApplyDto;
import com.chr.project.square.fms.dto.upload.*;
import com.chr.project.square.fms.entity.CoatingProcess;
import com.chr.project.square.fms.pojo.BindCellPo;
import com.chr.project.square.server.dto.InStationByCellCheckDto;
import com.chr.project.square.server.dto.InStationByTrayCheckDto;
import com.chr.project.square.server.request.DeviceRequest;
import com.chr.webservice.client.SoapClient;
import com.chr.webservice.client.WebserviceInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ClassName GetJsonModelController
 * Description
 * Create by 王浩
 * Date 2021/9/8 16:54
 */
@RequestMapping("bus/demo")
@RestController
@Api(value = "GetJsonModelController",tags = "其他接口只供参数查阅，直接请求无效")
public class GetJsonModelController {
    @PostMapping("/SECOND_LIQUID")
    @ApiOperation(value = "二次注液[SECOND_LIQUID]",notes = "二次注液")
    public ResponseEntity createDeviceData(@RequestBody DeviceRequest<UploadSecondLiquidDto> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success();
    }
    @ApiOperation(value = "氦检[HECHECK_RESULT]",notes = "氦检")
    @PostMapping("/HECHECK_RESULT")
    public ResponseEntity UploadHeCheckProcessDto(@RequestBody DeviceRequest<UploadHeCheckProcessDto> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success();
    }

    @PostMapping("/LASERWELD_RESULT")
    @ApiOperation(value = "焊接[LASERWELD_RESULT]",notes = "焊接")
    public ResponseEntity UploadLaserWeldResultDto(@RequestBody DeviceRequest<UploadLaserWeldResultDto> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success();
    }
    @PostMapping("/OUT_STATION_CHECK_TRAY")
    @ApiOperation(value = "托盘出库校验[OUT_STATION_CHECK_TRAY]",notes = "托盘出库校验")
    public ResponseEntity checkPltCellInfoService(@RequestBody DeviceRequest<PltOutStationCheckDto> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }

    @PostMapping("/EMPTY_CHECK")
    @ApiOperation(value = "空托盘校验[EMPTY_CHECK]",notes = "空托盘校验")
    public ResponseEntity emptyPltCheckService(@RequestBody DeviceRequest<String> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("/COATING_RESULT")
    @ApiOperation(value = "包膜[COATING_RESULT]",notes = "包膜")
    public ResponseEntity uploadCoatingResultService(@RequestBody DeviceRequest<List<CoatingProcess>> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("/IN_STATION_CHECK_CELL")
    @ApiOperation(value = "单机入站检验[IN_STATION_CHECK_CELL]",notes = "单机入站检验")
    public ResponseEntity IN_STATION_CHECK_CELL(@RequestBody DeviceRequest<InStationByCellCheckDto> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("/IN_STATION_TRAY_CHECK_CELL")
    @ApiOperation(value = "托盘入站检验[IN_STATION_TRAY_CHECK_CELL]",notes = "托盘入站检验")
    public ResponseEntity IN_STATION_TRAY_CHECK_CELL(@RequestBody DeviceRequest<InStationByTrayCheckDto> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }


    @PostMapping("/CHECK_PLT_CELL_INFO")
    @ApiOperation(value = "托盘电芯校验[CHECK_PLT_CELL_INFO]",notes = "托盘电芯校验")
    public ResponseEntity CHECK_PLT_CELL_INFO(@RequestBody DeviceRequest<PltOutStationCheckDto> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }
    @PostMapping("/REQUEST_PROCESS")
    @ApiOperation(value = "获取工艺参数[REQUEST_PROCESS]",notes = "获取工艺参数")
    public ResponseEntity REQUEST_PROCESS(@RequestBody DeviceRequest<RequestProcessDto> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }

    @PostMapping("/REQUEST_OCV1")
    @ApiOperation(value = "获取OCV2数据[BEAN_REQUEST_OCV1]",notes = "获取OCV2数据")
    public ResponseEntity BEAN_REQUEST_OCV1BEAN_REQUEST_OCV1(@RequestBody DeviceRequest<SplitPltApplyDto> data, @RequestHeader HttpHeaders headers){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }


    @PostMapping("/UPLOAD_DEVICEALARM")
    @ApiOperation(value = "设备报警[UPLOAD_DEVICEALARM]",notes = "设备报警")
    public ResponseEntity UPLOAD_DEVICEALARM(@RequestBody DeviceRequest<UploadDeviceAlarmDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }

    @PostMapping("/UPLOAD_DEVICEAREALTIMESTATE")
    @ApiOperation(value = "设备状态[UPLOAD_DEVICEAREALTIMESTATE]",notes = "设备状态")
    public ResponseEntity UPLOAD_DEVICEAREALTIMESTATE(@RequestBody DeviceRequest<UpLoadDeviceRealTimeStateDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }

    @PostMapping("/UPLOAD_DEVICEPERFORMANCE")
    @ApiOperation(value = "设备绩效[UPLOAD_DEVICEPERFORMANCE]",notes = "设备绩效")
    public ResponseEntity UPLOAD_DEVICEPERFORMANCE(@RequestBody DeviceRequest<UploadDevicePerformanceDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }

    @PostMapping("/SUBMIT_CELL_SAP")
    @ApiOperation(value = "入半成品库报工[SUBMIT_CELL_SAP]",notes = "报工")
    public ResponseEntity SUBMIT_CELL_SAP(@RequestBody DeviceRequest<PltOutStationCheckDto> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }

    @PostMapping("/SINGLE_SPLIT_BIND")
    @ApiOperation(value = "单电芯拆组盘，状态0组盘，1拆盘，2整框拆盘[SINGLE_SPLIT_BIND]",notes = "单电芯拆组盘，状态0组盘，1拆盘，2整框拆盘")
    public ResponseEntity SINGLE_SPLIT_BIND(@RequestBody DeviceRequest<BindCellPo> data){
        return ResponseEntity.success(data.getData(),ResponseEntity.DataType.JSON);
    }

    @PostMapping("/ws")
    public ResponseEntity reloadWsdl(@RequestBody Request<WebserviceInfo> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(SoapClient.pullSoapInfo(data.getData()));
    }
    @PostMapping("/ws/invoke")
    public ResponseEntity invokeWsdl(@RequestBody Request<WebserviceInfo> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
            List<Object> values =data.getData().getValues();
            if(values!=null && values.size()>0)
                return ResponseEntity.success(SoapClient.invoke(data.getData(),values.toArray()));
            else
                return ResponseEntity.success(SoapClient.invoke(data.getData()));
    }

}
