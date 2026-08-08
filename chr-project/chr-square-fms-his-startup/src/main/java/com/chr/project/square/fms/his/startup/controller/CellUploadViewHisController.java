package com.chr.project.square.fms.his.startup.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.his.entity.CellProductProcessViewHis;
import com.chr.project.square.fms.his.entity.CellUploadView;
import com.chr.project.square.fms.his.service.CellUploadViewHisService;
import com.chr.project.square.fms.his.startup.common.FmsUrlConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("celluploadviewhis")
public class CellUploadViewHisController extends BaseController<CellUploadViewHisService, CellUploadView> {

    @Autowired
    private CellUploadViewHisService celluploadviewService;

    @Override
    protected CellUploadViewHisService service() {
        return celluploadviewService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+ FmsUrlConstant.FMS_URL_CELL_ROOT_GET_CELLS_PROCESS_FLOW_CODE)
    public ResponseEntity<List<CellProductProcessViewHis>> selectCellProcessByCode(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAM_EMPTY);
        return ResponseEntity.success(celluploadviewService.selectCellProcessByCode(data.getData()));
    }
}