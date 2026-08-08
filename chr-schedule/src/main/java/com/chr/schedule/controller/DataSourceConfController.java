package com.chr.schedule.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.schedule.entity.DataSourceConf;
import com.chr.schedule.entity.ReportMeta;
import com.chr.schedule.service.DataSourceConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Class DataSourceConfController
 * @author: wanghao
 * @Date:2022/3/29 9:53
 * @Version 1.0
 */
@RestController
@RequestMapping("dsconf")
public class DataSourceConfController  extends BaseController<DataSourceConfService, DataSourceConf> {
    @Autowired
    private  DataSourceConfService dataSourceConfService;
    @Override
    protected DataSourceConfService service() {
        return dataSourceConfService;
    }
    @PostMapping("query-script")
    public ResponseEntity getScriptById(@RequestBody Request<String> data){
        if(!Request.isRequest(data)){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(dataSourceConfService.getScriptById(data.getData()));
    }
    @PostMapping("save-script")
    public ResponseEntity updateScript(@RequestBody  Request<DataSourceConf> data){
        if(!Request.isRequest(data)){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(dataSourceConfService.updateScript(data.getData().getConfigure(),data.getData().getId()));
    }
}
