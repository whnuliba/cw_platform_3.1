package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.SplitPltApply;
import com.chr.project.square.fms.entity.SupEleResult;
import com.chr.project.square.fms.service.SplitPltApplyService;
import com.chr.project.square.fms.service.SupEleResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_SPLIT_PLT_APPLY_ROOT)
public class SplitPltApplyController  extends BaseLongController<SplitPltApplyService, SplitPltApply> {

    @Autowired
    private SplitPltApplyService splitPltApplyService;

    @Override
    protected SplitPltApplyService service() {
        return splitPltApplyService;
    }
}
