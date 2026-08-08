package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.HisCapReport;
import com.chr.project.square.fms.service.HisCapReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.fms.controller
 * @ClassName: HisCapReportController
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/22 15:19
 * @Version: 1.0
 */
@RestController
@CrossOrigin
@RequestMapping(FmsUrlConstant.FMS_URL_HIS_CAP_REPORT)
public class HisCapReportController extends BaseController<HisCapReportService, HisCapReport> {

    @Autowired
    private HisCapReportService hiscapreportService;

    @Override
    protected HisCapReportService service() {
        return hiscapreportService;
    }
}
