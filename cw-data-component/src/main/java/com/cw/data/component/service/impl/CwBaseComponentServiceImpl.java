package com.cw.data.component.service.impl;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwBaseComponentMapper;
import com.cw.data.component.model.CwBaseComponent;
import com.cw.data.component.service.CwBaseComponentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;
/**
 * @Author: wanghao
 * @Description: CwBaseComponentServiceImpl  创建基表信息
 * @Date: Create in 9:24 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwBaseComponentServiceImpl extends BaseComponentServiceImpl<CwBaseComponentMapper, CwBaseComponent> implements CwBaseComponentService {
    @Autowired
    protected CwBaseComponentMapper cwBaseComponentMapper;

    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Override
    protected CwBaseComponentMapper mapper() {
        return cwBaseComponentMapper;
    }

    @Override
    protected CwBaseComponent defaultModel() {
        return new CwBaseComponent();
    }

    @Override
    protected String tableName() {
        return CwBaseComponent.getTableName(CwBaseComponent.class);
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
