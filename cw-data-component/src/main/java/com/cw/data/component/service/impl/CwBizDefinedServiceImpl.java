package com.cw.data.component.service.impl;

import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwBizDefinedMapper;
import com.cw.data.component.model.CwBizDefined;
import com.cw.data.component.service.CwBizDefinedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;

/**
 * @Author: wanghao
 * @Description: CwBizDefinedServiceImpl
 * @Date: Create in 18:46 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwBizDefinedServiceImpl extends BaseComponentServiceImpl<CwBizDefinedMapper, CwBizDefined> implements CwBizDefinedService {
    @Autowired
    private CwBizDefinedMapper cwBizDefinedMapper;
    @Override
    protected CwBizDefinedMapper mapper() {
        return cwBizDefinedMapper;
    }

    @Override
    protected CwBizDefined defaultModel() {
        return new CwBizDefined();
    }

    @Override
    protected String tableName() {
        return CwBizDefined.getTableName(CwBizDefined.class);
    }

    @Override
    protected Connection connection() {
        return null;
    }
}
