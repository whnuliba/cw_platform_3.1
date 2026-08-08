package com.chr.fms.process.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.fms.process.FmsProcessUrlConstant;
import com.chr.fms.process.entity.ProcessDetailsHis;
import com.chr.fms.process.entity.ProcessDetailsTmp;
import com.chr.fms.process.service.ProcessDetailsHisServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.fms.process.controller
 * @ClassName: ProcessDetailsHisController
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/08/31 09:41
 * @Version: 1.0
 */
@RestController
@RequestMapping(FmsProcessUrlConstant.FMS_URL_PROCESS_DETAILS_HIS_DATA_ROOT)
public class ProcessDetailsHisController extends BaseController<ProcessDetailsHisServer, ProcessDetailsHis> {

    @Autowired
    private ProcessDetailsHisServer processDetailsHisServer;

    @Override
    protected ProcessDetailsHisServer service() {
        return processDetailsHisServer;
    }


    @PostMapping(FmsProcessUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsProcessUrlConstant.FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_PID)
    public ResponseEntity<ProcessDetailsTmp> getProcessDts(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(processDetailsHisServer.selectByFlowDtId(data.getData()));
    }
}
