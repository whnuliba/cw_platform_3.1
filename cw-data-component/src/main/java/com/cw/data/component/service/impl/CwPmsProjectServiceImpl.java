package com.cw.data.component.service.impl;

import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwPmsProjectMapper;
import com.cw.data.component.model.CwPmsProject;
import com.cw.data.component.service.CwPmsProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;

/**
 * @Author: wanghao
 * @Description: CwPmsProjectServiceImpl
 * @Date: Create in 9:05 2024/2/22
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwPmsProjectServiceImpl  extends BaseComponentServiceImpl<CwPmsProjectMapper, CwPmsProject> implements CwPmsProjectService {
    @Autowired
    private CwPmsProjectMapper cwPmsProjectMapper;
    @Override
    protected CwPmsProjectMapper mapper() {
        return cwPmsProjectMapper;
    }

    @Override
    protected CwPmsProject defaultModel() {
        return new CwPmsProject();
    }

    @Override
    protected String tableName() {
        return CwPmsProject.getTableName(CwPmsProject.class);
    }

    @Override
    protected Connection connection() {
        return null;
    }
}
