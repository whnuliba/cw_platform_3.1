package com.cw.data.component.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.sso.annotation.Anonymous;
import com.cw.base.controller.ComponentBaseController;
import com.cw.base.eo.SqlInsert;
import com.cw.data.component.model.CwDynTableDatasource;
import com.cw.data.component.service.CwDynTableDatasourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDynTableDatasourceController
 * @Date: Create in 13:09 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("dyn-ds")
public class CwDynTableDatasourceController  extends ComponentBaseController<CwDynTableDatasourceService, CwDynTableDatasource> {
    @Autowired
    private CwDynTableDatasourceService cwDynTableDatasourceService;
    @Override
    protected CwDynTableDatasourceService service() {
        return cwDynTableDatasourceService;
    }
    @Anonymous
    @PostMapping("createDataSourceAndDb")
    public ResponseEntity createDataSourceAndDb(@RequestBody Request<SqlInsert> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
         cwDynTableDatasourceService.createDataSourceAndDb(data.getData());
        return ResponseEntity.success();
    }
}
