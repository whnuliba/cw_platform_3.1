package com.chr.project.wcs.controller;

import com.chr.base.BaseController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.wcs.entity.InvPltProcTimeView;
import com.chr.project.square.wcs.entity.PltProcTimeView;
import com.chr.project.square.wcs.service.PltProcTimeViewService;
import com.chr.project.wcs.common.FmsUrlConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping(FmsUrlConstant.WCS_URL_PLTPROC_TIME_VIEW_ROOT)
public class PltProcTimeViewController {

    @Autowired
    private PltProcTimeViewService pltproctimeviewService;

    @PostMapping("list")
    public ResponseEntity<Page> list(@RequestBody Page<InvPltProcTimeView> data) {
        return ResponseEntity.success(pltproctimeviewService.getPages(data));
    }
}
