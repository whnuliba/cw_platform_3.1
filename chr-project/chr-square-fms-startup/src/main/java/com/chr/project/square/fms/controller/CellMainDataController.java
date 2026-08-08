package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.CellMainData;
import com.chr.project.square.fms.service.CellMainDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:55
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_CELL_DATA_ROOT)
public class CellMainDataController extends BaseLongController<CellMainDataService, CellMainData> {
    @Autowired
    private CellMainDataService cellMainDataService;

    @Override
    protected CellMainDataService service() {
        return cellMainDataService;
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CELL_DATA_ROOT_ALL)
    public ResponseEntity<List<CellMainData>> selectCellAll(){
        return ResponseEntity.success(cellMainDataService.selectCellAll());
    }
}
