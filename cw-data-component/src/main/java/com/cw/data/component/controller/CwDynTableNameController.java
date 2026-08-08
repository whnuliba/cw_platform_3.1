package com.cw.data.component.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.sso.annotation.Anonymous;
import com.cw.base.controller.ComponentBaseController;
import com.cw.base.eo.SqlQuery;
import com.cw.data.component.dto.TableNameDto;
import com.cw.data.component.model.CwDynTableName;
import com.cw.data.component.service.CwDynTableNameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDynTableNameController
 * @Date: Create in 12:46 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("dyn-table")
public class CwDynTableNameController extends ComponentBaseController<CwDynTableNameService, CwDynTableName> {
    @Autowired
    private CwDynTableNameService cwDynTableNameService;
    @Override
    protected CwDynTableNameService service() {
        return cwDynTableNameService;
    }

    @Anonymous
    @PostMapping("sync")
    public ResponseEntity synchronizationColumn(@RequestBody Request<TableNameDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        cwDynTableNameService.synchronizationColumn(data.getData().getDsName(),data.getData().getDbName(),data.getData().getTableName(),data.getData().getComments());
        return ResponseEntity.success();
    }
    @Anonymous
    @PostMapping("sync-db")
    public ResponseEntity synchronizationDbColumn(@RequestBody Request<TableNameDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        cwDynTableNameService.synchronizationDbColumn(data.getData().getDsName(),data.getData().getDbName(),data.getData().getTableName());
        return ResponseEntity.success();
    }


    @Anonymous
    @PostMapping("sync-table-view")
    public ResponseEntity createTableView(@RequestBody Request<TableNameDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        cwDynTableNameService.createViewScript(data.getData().getProjectPath(),data.getData().getDsName(),data.getData().getDbName(),data.getData().getTableName());
        return ResponseEntity.success();
    }
    @Anonymous
    @PostMapping("queryTableById")
    public ResponseEntity queryTableById(@RequestBody Request<String> data){
        return this.queryById(data);
    }
    @Override
    @Anonymous
    public ResponseEntity query(Request<SqlQuery> data) {
        return super.query(data);
    }

    @Override
    @Anonymous
    public ResponseEntity queryPage(Page<SqlQuery> data) {
        return super.queryPage(data);
    }
}
