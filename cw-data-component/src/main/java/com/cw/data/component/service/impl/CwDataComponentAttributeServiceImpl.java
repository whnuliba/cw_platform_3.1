package com.cw.data.component.service.impl;

import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwDataComponentAttributeMapper;
import com.cw.data.component.model.CwDataComponentAttribute;
import com.cw.data.component.service.CwDataComponentAttributeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * @Author: wanghao
 * @Description: CwDataComponentAttributeServiceImpl
 * @Date: Create in 11:16 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDataComponentAttributeServiceImpl  extends BaseComponentServiceImpl<CwDataComponentAttributeMapper, CwDataComponentAttribute> implements CwDataComponentAttributeService {
   @Autowired
   private CwDataComponentAttributeMapper cwDataComponentAttributeMapper;
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Override
    protected CwDataComponentAttributeMapper mapper() {
        return cwDataComponentAttributeMapper;
    }

    @Override
    protected CwDataComponentAttribute defaultModel() {
        return new CwDataComponentAttribute();
    }

    @Override
    protected String tableName() {
        return CwDataComponentAttribute.getTableName(CwDataComponentAttribute.class);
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
