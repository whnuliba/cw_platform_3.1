package com.cw.data.component.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.sso.annotation.Anonymous;
import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.dto.FieldRoleDto;
import com.cw.data.component.dto.TableRoleDto;
import com.cw.data.component.model.CwDynTableColumnRole;
import com.cw.data.component.service.CwDynTableColumnRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDynTableColumnRoleController
 * @Date: Create in 11:12 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("field-role")
public class CwDynTableColumnRoleController  extends ComponentBaseController<CwDynTableColumnRoleService, CwDynTableColumnRole> {
    @Autowired
    private CwDynTableColumnRoleService cwDynTableColumnRoleService;
    @Override
    protected CwDynTableColumnRoleService service() {
        return cwDynTableColumnRoleService;
    }

    @Anonymous
    @PostMapping("query-field")
    public ResponseEntity queryFieldBizCode(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = cwDynTableColumnRoleService.queryFieldBizCodeAndRole(data.getData());
        if(result.isSuccess())
            return ResponseEntity.success(result.getData());
        return ResponseEntity.error(result.getData());
    }

    @Anonymous
    @PostMapping("query-field-role")
    public ResponseEntity queryFieldBizCodeAndRole(@RequestBody Request<TableRoleDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = cwDynTableColumnRoleService.queryFieldBizCodeAndRole(data.getData().getTableId(),data.getData().getRoleCode());
        if(result.isSuccess())
            return ResponseEntity.success(result.getData());
        return ResponseEntity.error(result.getData());
    }
    @Anonymous
    @PostMapping("save-field")
    public ResponseEntity saveField(@RequestBody Request<FieldRoleDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = cwDynTableColumnRoleService.saveFieldRole(data.getData());
        if(result.isSuccess())
            return ResponseEntity.success(result.getData());
        return ResponseEntity.error("创建失败");
    }
}
