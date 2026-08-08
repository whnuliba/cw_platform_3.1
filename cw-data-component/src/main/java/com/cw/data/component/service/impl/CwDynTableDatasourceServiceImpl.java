package com.cw.data.component.service.impl;

import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.eo.SqlInsert;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.base.utils.TableUtils;
import com.cw.data.component.mapper.CwDynTableDatasourceMapper;
import com.cw.data.component.model.CwDynTableDatasource;
import com.cw.data.component.service.CwDynTableDatabaseService;
import com.cw.data.component.service.CwDynTableDatasourceService;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: CwDynTableDatasourceServiceImpl
 * @Date: Create in 13:03 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDynTableDatasourceServiceImpl extends BaseComponentServiceImpl<CwDynTableDatasourceMapper, CwDynTableDatasource> implements CwDynTableDatasourceService {
    @Autowired
    private CwDynTableDatasourceMapper cwDynTableDatasourceMapper;
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;

    @Autowired
    private CwDynTableDatabaseService cwDynTableDatabaseService;
    @Override
    protected CwDynTableDatasourceMapper mapper() {
        return cwDynTableDatasourceMapper;
    }

    @Override
    protected CwDynTableDatasource defaultModel() {
        return new CwDynTableDatasource();
    }
    @Override
    protected String tableName() {
        return CwDynTableDatasource.getTableName(CwDynTableDatasource.class);
    }
    @Override
    protected Connection connection() {
        try {
            return dynamicRoutingDataSource.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class,isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public Result createDataSourceAndDb(SqlInsert insert) {
        CwDynTableDatasourceService cwDynTableDatasourceService = (CwDynTableDatasourceService) AopContext.currentProxy();
        //判断地址
        Map<String,Object> data = insert.getData();
        if(!TableUtils.fieldIsNotNull(data,"JDBC_URI"))
            throw new BussinessException("URI不能为空");
        if(!TableUtils.fieldIsNotNull(data,"JDBC_USERNAME"))
            throw new BussinessException("JDBC_USERNAME不能为空");
        if(!TableUtils.fieldIsNotNull(data,"JDBC_DRIVER"))
            throw new BussinessException("JDBC_DRIVER不能为空");
        if(!TableUtils.fieldIsNotNull(data,"JDBC_PASSWORD"))
            throw new BussinessException("JDBC_PASSWORD不能为空");
        if(!TableUtils.fieldIsNotNull(data,"DS_NAME"))
            throw new BussinessException("DS_NAME不能为空");
        cwDynTableDatasourceService.createBaseComponent(insert);
        if(!data.containsKey("ID"))
            throw new BussinessException("没有获取到ID");
         //创建数据库
        Map<String,Object> map = new HashMap<>();
        if(data.containsKey("DS_NAME"))
            map.put("DATABASE_NAME",data.get("DS_NAME"));
        map.put("DS_ID",data.get("ID"));
        initCreateMap(setBaseField(),map);
        insert.setData(map);
        cwDynTableDatabaseService.createBaseComponent(insert);
        return Result.ok(true);
    }
}
