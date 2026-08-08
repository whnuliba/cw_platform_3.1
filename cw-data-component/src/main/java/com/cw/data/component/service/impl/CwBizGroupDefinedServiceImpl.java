package com.cw.data.component.service.impl;

import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwBizGroupDefinedMapper;
import com.cw.data.component.model.CwBizGroupDefined;
import com.cw.data.component.service.CwBizGroupDefinedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;

/**
 * @Author: wanghao
 * @Description: CwBizGroupDefinedServiceImpl
 * @Date: Create in 18:48 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwBizGroupDefinedServiceImpl extends BaseComponentServiceImpl<CwBizGroupDefinedMapper, CwBizGroupDefined> implements CwBizGroupDefinedService {
    @Autowired
    private CwBizGroupDefinedMapper cwBizGroupDefinedMapper;
    @Override
    protected CwBizGroupDefinedMapper mapper() {
        return cwBizGroupDefinedMapper;
    }

    @Override
    protected CwBizGroupDefined defaultModel() {
        return new CwBizGroupDefined();
    }

    @Override
    protected String tableName() {
        return CwBizGroupDefined.getTableName(CwBizGroupDefined.class);
    }

    @Override
    protected Connection connection() {
        return null;
    }
}
