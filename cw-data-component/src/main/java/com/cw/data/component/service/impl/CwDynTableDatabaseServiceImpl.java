package com.cw.data.component.service.impl;

import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwDynTableDatabaseMapper;
import com.cw.data.component.mapper.CwDynTableDatasourceMapper;
import com.cw.data.component.model.CwDynTableDatabase;
import com.cw.data.component.model.CwDynTableDatasource;
import com.cw.data.component.service.CwDynTableDatabaseService;
import com.cw.data.component.service.CwDynTableDatasourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * @Author: wanghao
 * @Description: CwDynTableDatabaseServiceImpl
 * @Date: Create in 13:06 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDynTableDatabaseServiceImpl extends BaseComponentServiceImpl<CwDynTableDatabaseMapper, CwDynTableDatabase> implements CwDynTableDatabaseService {
    @Autowired
    private CwDynTableDatabaseMapper cwDynTableDatabaseMapper;
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Override
    protected CwDynTableDatabaseMapper mapper() {
        return cwDynTableDatabaseMapper;
    }

    @Override
    protected CwDynTableDatabase defaultModel() {
        return new CwDynTableDatabase();
    }

    @Override
    protected String tableName() {
        return CwDynTableDatabase.getTableName(CwDynTableDatabase.class);
    }

    @Override
    protected Connection connection() {
        try {
            return dynamicRoutingDataSource.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
