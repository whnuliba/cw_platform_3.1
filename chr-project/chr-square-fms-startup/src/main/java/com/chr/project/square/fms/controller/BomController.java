package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.BomInfo;
import com.chr.project.square.fms.service.BomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wanghao
 * @date 2021/8/15 10:09
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_BOM_ROOT)
public class BomController extends BaseController<BomService, BomInfo> {
    @Autowired
    private BomService bomService;
    @Override
    protected BomService service() {
        return bomService;
    }



}
