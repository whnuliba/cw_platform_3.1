package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.fms.entity.ProcessFlowHis;
import com.chr.project.square.fms.service.ProcessFlowHisService;
import com.chr.project.square.fms.service.ProcessFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.fms.controller
 * @ClassName: ProcessFlowHisController
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/08/31 13:49
 * @Version: 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_HIS_DATA_ROOT)
public class ProcessFlowHisController extends BaseController<ProcessFlowHisService, ProcessFlowHis> {

    @Autowired
    private ProcessFlowHisService processFlowHisService;

    @Override
    protected ProcessFlowHisService service() {
        return processFlowHisService;
    }
}
