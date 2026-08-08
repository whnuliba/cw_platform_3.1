package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.base.UrlConstant;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.CellDtsDto;
import com.chr.project.square.fms.dto.CellUploadViewDto;
import com.chr.project.square.fms.dto.StopProcessDto;
import com.chr.project.square.fms.dto.UpdateCellLineOrderType;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.pojo.UpdateCellProcByCellPo;
import com.chr.project.square.fms.pojo.UpdateCellProcByTrayPo;
import com.chr.project.square.fms.service.CellFlowTrackService;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.vo.CellProductProcessViewVo;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/30 9:49
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_CELL_ROOT)
public class CellUploadController extends BaseLongController<CellUploadService, CellUpload> {
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private CellFlowTrackService cellFlowTrackService;
    @Override
    protected CellUploadService service() {
        return cellUploadService;
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_ROOT_GET_CELLS)
    public ResponseEntity<Page> getCells(@RequestBody Page<CellUploadViewDto> data){
        return ResponseEntity.success(cellUploadService.getCells(data));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CELL_ROOT_GET_CELL_FLOWS)
    public ResponseEntity<List<CellFlowTrackView>> getCellFlows(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
         return ResponseEntity.success(cellFlowTrackService.selectByCellId(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CELL_ROOT_GET_CELLS_PROCESS_VALUE)
    public ResponseEntity<List<CellProductProcessViewVo>> getCellValueByProcess(@RequestBody Request<CellDtsDto> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
             Result<List<CellProductProcessViewVo>>  result = cellUploadService.cellValueByProcess(data.getData());
             List<CellProductProcessViewVo> lst = result.getData();
             return ResponseEntity.success(lst);
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CELL_ROOT_GET_CELLS_PROCESS_FLOW)
    public ResponseEntity<List<CellProductProcessView>> selectCellProductProcess(@RequestBody Request<String> data){
       if(!Request.isRequest(data))
           return ResponseEntity.error(ErrorCode.PARAM_EMPTY);
       return ResponseEntity.success(cellUploadService.selectCellProductProcess(data.getData()));
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CELL_ROOT_GET_CELLS_PROCESS_FLOW_CODE)
    public ResponseEntity<List<CellProductProcessView>> selectCellProcessByCode(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAM_EMPTY);
        return ResponseEntity.success(cellUploadService.selectCellProcessByCode(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CELL_ROOT_GET_CELL_BY_TRAY_NO)
    public ResponseEntity<List<CellUploadView>> loadCellsByTrayNo(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAM_EMPTY);
        return ResponseEntity.success(cellUploadService.selectByTrayTrayNo(data.getData()));
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_MANUAL_ADD_ROOT)
    public ResponseEntity manualSave(@RequestBody Request<CellUpload> data){
        return ResponseEntity.success(service().manualSave(data.getData()));
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_CHG_PROC_BY_TRAY)
    public ResponseEntity  changeProcessByTrayCode(@RequestBody Request<UpdateCellProcByTrayPo> data){
      if(!Request.isRequest(data))
          return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
      if(!StringUtil.isNoneEmpty(data.getData().getTrayNo()) ||!StringUtil.isNoneEmpty(data.getData().getProcessId()) )
          return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
      Result result =cellUploadService.changeProcessByTrayCode(data.getData().getTrayNo(),data.getData().getProcessId());
      if(!result.isSuccess())
          return ResponseEntity.error(result.getMessage());
        return ResponseEntity.success("ok");
    }
    /**
     * 通过电芯变更电池工艺
     * @return
     */
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_CHG_PROC_BY_CELL)
    public ResponseEntity  changeProcessByCellBarCode(@RequestBody Request<UpdateCellProcByCellPo> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty(data.getData().getCellBarCode()) ||!StringUtil.isNoneEmpty(data.getData().getProcessId()) )
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        Result result =cellUploadService.changeProcessByCellBarCode(data.getData().getCellBarCode(),data.getData().getProcessId());
        if(!result.isSuccess())
            return ResponseEntity.error(result.getMessage());
        return ResponseEntity.success("ok");
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_CANCEL_BY_CELL)
    public ResponseEntity CellCancel(@RequestBody Request<List<String>> data){
       return ResponseEntity.success(cellUploadService.updateCellStateByNotTray(Constant.CellStates.CANCEL.getValue(),
               data.getData(),Constant.LineStates.OFFLINE.getValue()));
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_SINGLE_SPLIT)
    public ResponseEntity singleCellSplit(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty(data.getData())){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        String [] cells = data.getData().split(",");
        if(cells.length==0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        Result result = cellUploadService.singleCellSplit(cells);
        if(result.isSuccess())
            return ResponseEntity.success("ok");
        return ResponseEntity.error(result.getMessage());
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_STOP_PROCESS_FILTER)
    public ResponseEntity updateStopProcessCodeByCellBarCodes(@RequestBody Request<StopProcessDto> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        Result result = cellUploadService.updateStopProcessCodeByCellBarCodes(data.getData());
        if(!result.isSuccess())
            return ResponseEntity.error(result.getMessage());
        return ResponseEntity.success();
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_STOP_PROCESS_UNFILTER)
    public ResponseEntity cancelStopProcessCodeByCellBarCodes(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        Result result = cellUploadService.cancelStopProcessCodeByCellBarCodes(data.getData());
        if(!result.isSuccess())
            return ResponseEntity.error(result.getMessage());
        return ResponseEntity.success();
    }


    @PostMapping(FmsUrlConstant.FMS_URL_CELL_UPDATE_LINE_ORDER_TYPE)
    public ResponseEntity updateLineOrderTypeByCellBarCodes(@RequestBody Request<UpdateCellLineOrderType> data){
       if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        Result result = cellUploadService.updateLineOrderTypeByCellBarCodes(data.getData());
        if(!result.isSuccess())
            return ResponseEntity.error(result.getMessage());
        return ResponseEntity.success();

    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CELL_SCAN_INFO_PROCESS)
    public ResponseEntity selectScanCellBarCode(@RequestBody  Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
     return ResponseEntity.success(cellUploadService.selectScanCellBarCode(data.getData()));
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CELL_SCAN_INFO_PROP)
    public ResponseEntity selectScanCellProp(@RequestBody  Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(cellUploadService.selectByCellBarCode(data.getData()));
    }

}
