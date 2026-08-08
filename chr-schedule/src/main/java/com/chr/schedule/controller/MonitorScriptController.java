package com.chr.schedule.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.schedule.entity.MonitorScript;
import com.chr.schedule.service.MonitorScriptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Class MonitorScriptController
 * @author: wanghao
 * @Date:2022/4/3 11:50
 * @Version 1.0
 */
@RestController
@RequestMapping("monitor-drawing")
public class MonitorScriptController  extends BaseController<MonitorScriptService, MonitorScript> {
    @Autowired
    private MonitorScriptService monitorScriptService;
    @Override
    protected MonitorScriptService service() {
        return monitorScriptService;
    }

    @PostMapping("guest/list")
    public ResponseEntity<Page> getAll(@RequestBody Page<MonitorScript> data){
        return ResponseEntity.success(monitorScriptService.getPages(data));
    }

    @PostMapping("guest/get-script")
    public ResponseEntity getMonitorScript(@RequestBody Request<String> data){
        if(!Request.isRequest(data)){
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(monitorScriptService.selectScriptById(data.getData()));
    }
}
