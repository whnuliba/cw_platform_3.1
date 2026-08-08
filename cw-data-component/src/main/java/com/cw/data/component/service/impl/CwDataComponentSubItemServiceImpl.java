package com.cw.data.component.service.impl;

import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwDataComponentSubItemMapper;
import com.cw.data.component.model.CwDataComponentSubItem;
import com.cw.data.component.service.CwDataComponentSubItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * @Author: wanghao
 * @Description: CwDataComponentSubItemServiceImpl
 * @Date: Create in 11:27 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDataComponentSubItemServiceImpl  extends BaseComponentServiceImpl<CwDataComponentSubItemMapper, CwDataComponentSubItem> implements CwDataComponentSubItemService {
    @Autowired
    private CwDataComponentSubItemMapper cwDataComponentSubItemMapper;
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Override
    protected CwDataComponentSubItemMapper mapper() {
        return cwDataComponentSubItemMapper;
    }
    @Override
    protected CwDataComponentSubItem defaultModel() {
        return new CwDataComponentSubItem();
    }

    @Override
    protected String tableName() {
        return CwDataComponentSubItem.getTableName(CwDataComponentSubItem.class);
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
