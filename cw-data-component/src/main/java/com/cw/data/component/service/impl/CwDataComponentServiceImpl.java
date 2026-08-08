package com.cw.data.component.service.impl;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwDataComponentMapper;
import com.cw.data.component.model.CwDataComponent;
import com.cw.data.component.service.CwDataComponentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * @Author: wanghao
 * @Description: CwDataComponentServiceImpl
 * @Date: Create in 9:21 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDataComponentServiceImpl extends BaseComponentServiceImpl<CwDataComponentMapper, CwDataComponent> implements CwDataComponentService {
    @Autowired
    protected CwDataComponentMapper cwDataComponentMapper;
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Override
    protected CwDataComponentMapper mapper() {
        return cwDataComponentMapper ;
    }

    @Override
    protected CwDataComponent defaultModel() {
        return new CwDataComponent();
    }

    @Override
    protected String tableName() {
        return  CwDataComponent.getTableName(CwDataComponent.class);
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
