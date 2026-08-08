package com.cw.data.component.service.impl;

import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwBizDefinedRelationAttributeMapper;
import com.cw.data.component.model.CwBizDefinedRelationAttribute;
import com.cw.data.component.service.CwBizDefinedRelationAttributeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;

/**
 * @Author: wanghao
 * @Description: CwBizDefinedRelationAttributeServiceImpl
 * @Date: Create in 18:47 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwBizDefinedRelationAttributeServiceImpl extends BaseComponentServiceImpl<CwBizDefinedRelationAttributeMapper, CwBizDefinedRelationAttribute> implements CwBizDefinedRelationAttributeService {
    @Autowired
    private CwBizDefinedRelationAttributeMapper cwBizDefinedRelationAttributeMapper;
    @Override
    protected CwBizDefinedRelationAttributeMapper mapper() {
        return cwBizDefinedRelationAttributeMapper;
    }

    @Override
    protected CwBizDefinedRelationAttribute defaultModel() {
        return new CwBizDefinedRelationAttribute();
    }

    @Override
    protected String tableName() {
        return CwBizDefinedRelationAttribute.getTableName(CwBizDefinedRelationAttribute.class);
    }

    @Override
    protected Connection connection() {
        return null;
    }
}
