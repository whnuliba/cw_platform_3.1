package com.cw.data.component.service.impl;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwDataComponentItemMapper;
import com.cw.data.component.model.CwDataComponentItem;
import com.cw.data.component.service.CwDataComponentItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * @Author: wanghao
 * @Description: CwDataComponentItemServiceImpl
 * @Date: Create in 11:19 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDataComponentItemServiceImpl extends BaseComponentServiceImpl<CwDataComponentItemMapper, CwDataComponentItem> implements CwDataComponentItemService {

    @Autowired
    private CwDataComponentItemMapper cwDataComponentItemMapper;
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Override
    protected CwDataComponentItemMapper mapper() {
        return cwDataComponentItemMapper;
    }
    @Override
    protected CwDataComponentItem defaultModel() {
        return new CwDataComponentItem();
    }
    @Override
    protected String tableName() {
        return CwDataComponentItem.getTableName(CwDataComponentItem.class);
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
