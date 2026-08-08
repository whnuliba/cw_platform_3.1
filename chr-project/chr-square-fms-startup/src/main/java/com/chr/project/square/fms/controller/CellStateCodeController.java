package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.CellStateCode;
import com.chr.project.square.fms.service.CellStateCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * ClassName CellStateCodeController
 * Description
 * Create by 王浩
 * Date 2021/9/13 21:08
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_CELL_STATE_CODE)
public class CellStateCodeController extends BaseController<CellStateCodeService, CellStateCode> {
    @Autowired
    private CellStateCodeService cellStateCodeService;
    @Override
    protected CellStateCodeService service() {
        return cellStateCodeService;
    }
}
