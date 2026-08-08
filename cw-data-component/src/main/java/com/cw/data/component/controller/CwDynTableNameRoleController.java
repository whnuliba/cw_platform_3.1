package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwDynTableNameRole;
import com.cw.data.component.service.CwDynTableNameRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDynTableNameRoleController
 * @Date: Create in 11:11 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("table-role")
public class CwDynTableNameRoleController  extends ComponentBaseController<CwDynTableNameRoleService, CwDynTableNameRole> {
    @Autowired
    private CwDynTableNameRoleService cwDynTableNameRoleService;
    @Override
    protected CwDynTableNameRoleService service() {
        return cwDynTableNameRoleService;
    }
}
