package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.mapper.FmsToMesInterMapper;
import com.chr.project.square.fms.service.FmsToMesInterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ClassName FmsToMesInterServiceImpl
 * Description
 * Create by 王浩
 * Date 2021/9/23 16:51
 */
@Service
public class FmsToMesInterServiceImpl extends BaseServiceImpl<FmsToMesInterMapper, FmsToMesInter> implements FmsToMesInterService {
    @Autowired
    private FmsToMesInterMapper fmsToMesInterMapper;

    @Override
    protected FmsToMesInterMapper mapper() {
        return fmsToMesInterMapper;
    }

    @Override
    protected FmsToMesInter defaultModel() {
        return new FmsToMesInter();
    }

    @Override
    public Page<FmsToMesInter> getPages(Page<FmsToMesInter> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave");
        Page<FmsToMesInter> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }

    @Override
    public FmsToMesInter selectByResourceKey(String resourceKey) {
        return fmsToMesInterMapper.selectByResourceKey(resourceKey);
    }

    @Override
    public int deleteByResourceKey(String resourceKey) {
        return fmsToMesInterMapper.deleteByResourceKey(resourceKey);
    }

    @Override
    public int recordPostCount(String resourceKey) {
        return fmsToMesInterMapper.recordPostCount(resourceKey);
    }

    @Override
    public List<FmsToMesInter> getAllByBizCode(String bizCode) {
        return fmsToMesInterMapper.getAllByBizCode(bizCode);
    }

    @Override
    public List<FmsToMesInter> getAllErrorNotWireRedis(Integer type, List<Integer> sendState) {
        return fmsToMesInterMapper.getAllErrorNotWireRedis(type, sendState);
    }

    @Override
    public int reloadPostCount(FmsToMesInter fmsToMesInter) {
        return fmsToMesInterMapper.reloadPostCount(fmsToMesInter);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public int updateSendStateByResourceKey(Integer sendState, String id) {
        int i = fmsToMesInterMapper.updateSendStateByResourceKey(sendState, id);
        if (i <= 0)
            throw new BussinessException("MES日志更新失败");
        return i;
    }

    @Override
    public int deleteByCreateTime(String time, int sendState) {
        return fmsToMesInterMapper.deleteByCreateTime(time,sendState);
    }
}
