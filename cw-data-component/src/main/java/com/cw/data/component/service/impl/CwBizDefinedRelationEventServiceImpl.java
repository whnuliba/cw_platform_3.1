package com.cw.data.component.service.impl;

import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwBizDefinedRelationEventMapper;
import com.cw.data.component.model.CwBizDefinedRelationEvent;
import com.cw.data.component.service.CwBizDefinedRelationEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;

/**
 * @Author: wanghao
 * @Description: CwBizDefinedRelationEventServiceImpl
 * @Date: Create in 18:47 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwBizDefinedRelationEventServiceImpl extends BaseComponentServiceImpl<CwBizDefinedRelationEventMapper, CwBizDefinedRelationEvent> implements CwBizDefinedRelationEventService {
    @Autowired
    private CwBizDefinedRelationEventMapper cwBizDefinedRelationEventMapper;
    @Override
    protected CwBizDefinedRelationEventMapper mapper() {
        return cwBizDefinedRelationEventMapper;
    }

    @Override
    protected CwBizDefinedRelationEvent defaultModel() {
        return new CwBizDefinedRelationEvent();
    }

    @Override
    protected String tableName() {
        return CwBizDefinedRelationEvent.getTableName(CwBizDefinedRelationEvent.class);
    }

    @Override
    protected Connection connection() {
        return null;
    }
}
