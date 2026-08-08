package com.cw.data.component.service.impl;

import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwDynTableColumnMapper;
import com.cw.data.component.mapper.CwDynTableNameMapper;
import com.cw.data.component.model.CwDynTableColumn;
import com.cw.data.component.model.CwDynTableName;
import com.cw.data.component.service.CwDynTableColumnService;
import com.cw.data.component.service.CwDynTableNameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * @Author: wanghao
 * @Description: CwDynTableColumnServiceImpl
 * @Date: Create in 12:49 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDynTableColumnServiceImpl extends BaseComponentServiceImpl<CwDynTableColumnMapper, CwDynTableColumn> implements CwDynTableColumnService {
   @Autowired
   private CwDynTableColumnMapper cwDynTableColumnMapper;
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Override
    protected CwDynTableColumnMapper mapper() {
        return cwDynTableColumnMapper;
    }

    @Override
    protected CwDynTableColumn defaultModel() {
        return new CwDynTableColumn();
    }

    @Override
    protected String tableName() {
        return CwDynTableColumn.getTableName(CwDynTableColumn.class);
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
