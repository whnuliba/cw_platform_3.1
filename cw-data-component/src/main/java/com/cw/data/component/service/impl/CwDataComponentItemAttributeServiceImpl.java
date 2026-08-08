package com.cw.data.component.service.impl;

import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwDataComponentItemAttributeMapper;
import com.cw.data.component.mapper.CwDataComponentItemMapper;
import com.cw.data.component.model.CwDataComponentItem;
import com.cw.data.component.model.CwDataComponentItemAttribute;
import com.cw.data.component.service.CwDataComponentItemAttributeService;
import com.cw.data.component.service.CwDataComponentItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * @Author: wanghao
 * @Description: CwDataComponentItemAttributeServiceImpl
 * @Date: Create in 11:25 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDataComponentItemAttributeServiceImpl extends BaseComponentServiceImpl<CwDataComponentItemAttributeMapper, CwDataComponentItemAttribute> implements CwDataComponentItemAttributeService {
    @Autowired
    private CwDataComponentItemAttributeMapper cwDataComponentItemAttributeMapper;
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Override
    protected CwDataComponentItemAttributeMapper mapper() {
        return cwDataComponentItemAttributeMapper;
    }

    @Override
    protected CwDataComponentItemAttribute defaultModel() {
        return new CwDataComponentItemAttribute();
    }

    @Override
    protected String tableName() {
        return CwDataComponentItemAttribute.getTableName(CwDataComponentItemAttribute.class);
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
