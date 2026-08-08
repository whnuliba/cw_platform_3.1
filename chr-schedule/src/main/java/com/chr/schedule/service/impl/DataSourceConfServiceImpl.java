package com.chr.schedule.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DataSource;
import com.chr.multds.dynamic.LoadDataSource;
import com.chr.schedule.entity.DataSourceConf;
import com.chr.schedule.mapper.DataSourceConfMapper;
import com.chr.schedule.service.DataSourceConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Class DataSourceConfServiceImpl
 * @author: wanghao
 * @Date:2022/3/29 9:51
 * @Version 1.0
 */
@Service
public class DataSourceConfServiceImpl extends BaseServiceImpl<DataSourceConfMapper, DataSourceConf> implements DataSourceConfService {
    @Autowired
    private LoadDataSource loadDataSource;
    @Autowired
    private DataSourceConfMapper dataSourceConfMapper;
    @Autowired
    private RedisClientService redisClientService;
    @Override
    protected DataSourceConfMapper mapper() {
        return dataSourceConfMapper;
    }

    @Override
    protected DataSourceConf defaultModel() {
        return new DataSourceConf();
    }

    @Override
    
    public int del(String Id) {
        DataSourceConf sourceConf = dataSourceConfMapper.selectByPrimaryKey(Id);
        int i= dataSourceConfMapper.deleteByPrimaryKey(Id);
        if(i>0){
            redisClientService.del(Constant.EXT_DATA_SOURCE_CACHE_KEY+Id);
        }
        return i;
    }
    @Override
    
    public int save(DataSourceConf dataSourceConf) {
        return super.save(dataSourceConf);
    }

    @Override
    
    public Page<DataSourceConf> getPages(Page<DataSourceConf> page) {
        return super.getPages(page);
    }

    @Override
    
    public int edit(DataSourceConf dataSourceConf) {
        return super.edit(dataSourceConf);
    }
    @Override
    
    public DataSourceConf getScriptById(String data) {
        return dataSourceConfMapper.selectByPrimaryKey(data);
    }
    @Override
    
    public int updateScript(String scripts,String id){

        int i = dataSourceConfMapper.updateScript(scripts,id);
        if(i>0){
            DataSourceConf sourceConf = dataSourceConfMapper.selectByPrimaryKey(id);
            redisClientService.hashPut(Constant.EXT_DATA_SOURCE_CACHE_KEY,sourceConf.getDsCode(),scripts);
        }
        return i;
    }

    @Override
    public List<DataSourceConf> selectByDsCode(String dsCode) {
        return dataSourceConfMapper.selectByDsCode(dsCode);
    }
}
