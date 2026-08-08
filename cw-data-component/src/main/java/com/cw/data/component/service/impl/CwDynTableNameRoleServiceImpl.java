package com.cw.data.component.service.impl;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwDynTableNameRoleMapper;
import com.cw.data.component.model.CwDynTableNameRole;
import com.cw.data.component.service.CwDynTableNameRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;

/**
 * @Author: wanghao
 * @Description: CwDynTableNameRoleServiceImpl
 * @Date: Create in 11:07 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDynTableNameRoleServiceImpl  extends BaseComponentServiceImpl<CwDynTableNameRoleMapper, CwDynTableNameRole> implements CwDynTableNameRoleService {
    @Autowired
    private CwDynTableNameRoleMapper cwDynTableNameRoleMapper;
    @Override
    protected CwDynTableNameRoleMapper mapper() {
        return cwDynTableNameRoleMapper;
    }

    @Override
    protected CwDynTableNameRole defaultModel() {
        return new CwDynTableNameRole();
    }

    @Override
    protected String tableName() {
        return CwDynTableNameRole.getTableName(CwDynTableNameRole.class);
    }

    @Override
    protected Connection connection() {
        return null;
    }


}
