package com.chr.schedule.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DataSource;
import com.chr.schedule.entity.MonitorScript;
import com.chr.schedule.mapper.MonitorScriptMapper;
import com.chr.schedule.service.MonitorScriptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Class MonitorScriptServiceImpl
 * @author: wanghao
 * @Date:2022/4/3 11:24
 * @Version 1.0
 */
@Service
public class MonitorScriptServiceImpl extends BaseServiceImpl<MonitorScriptMapper, MonitorScript> implements MonitorScriptService {
    @Autowired
    private MonitorScriptMapper monitorScriptMapper;
    @Override
    protected MonitorScriptMapper mapper() {
        return monitorScriptMapper;
    }

    @Override
    protected MonitorScript defaultModel() {
        return new MonitorScript();
    }

    @Override
    
    public Page<MonitorScript> getPages(Page<MonitorScript> page) {
        return super.getPages(page);
    }

    @Override
    
    public int del(String Id) {
        return super.del(Id);
    }

    @Override
    
    public int save(MonitorScript monitorScript) {
        return super.save(monitorScript);
    }
    @Override
    
    public int edit(MonitorScript monitorScript) {
        monitorScript.updateInit();
        return monitorScriptMapper.updateByPrimaryKeyWithBLOBs(monitorScript);
    }

    @Override
    
    public String selectScriptById(String id) {
        return monitorScriptMapper.selectScriptById(id);
    }
}
