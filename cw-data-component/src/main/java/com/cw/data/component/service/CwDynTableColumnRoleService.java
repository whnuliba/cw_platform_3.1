package com.cw.data.component.service;

import com.chr.common.result.Result;
import com.cw.base.service.BaseComponentService;
import com.cw.data.component.dto.FieldRoleDto;
import com.cw.data.component.model.CwDynTableColumnRole;

/**
 * @Author: wanghao
 * @Description: CwDynTableColumnRoleService
 * @Date: Create in 11:09 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface CwDynTableColumnRoleService  extends BaseComponentService<CwDynTableColumnRole> {
    Result queryFieldBizCodeAndRole(String bizCode);
    Result queryFieldBizCodeAndRole(String bizCode,String roleCode);
    Result saveFieldRole(FieldRoleDto fieldRoleDto);
}
