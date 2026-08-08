package com.chr.fms.process.controller;

import com.chr.base.BaseController;
import com.chr.fms.process.FmsProcessUrlConstant;
import com.chr.fms.process.entity.ProcessFlowHis;
import com.chr.fms.process.service.ProcessFlowHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.fms.process.controller
 * @ClassName: ProcessFlowHisController
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/08/31 13:49
 * @Version: 1.0
 */
@RestController
@RequestMapping(FmsProcessUrlConstant.FMS_URL_PROCESS_FLOW_HIS_DATA_ROOT)
public class ProcessFlowHisController extends BaseController<ProcessFlowHisService, ProcessFlowHis> {

    @Autowired
    private ProcessFlowHisService processFlowHisService;

    @Override
    protected ProcessFlowHisService service() {
        return processFlowHisService;
    }
}
