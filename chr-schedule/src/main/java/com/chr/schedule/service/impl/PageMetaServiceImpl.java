package com.chr.schedule.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.cache.RedisClientService;
import com.chr.common.Assert;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DataSource;
import com.chr.schedule.entity.PageMeta;
import com.chr.schedule.entity.ReportMeta;
import com.chr.schedule.mapper.PageMetaMapper;
import com.chr.schedule.service.PageMetaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Class PageMetaServiceImpl
 * @author: wanghao
 * @Date:2022/4/24 10:38
 * @Version 1.0
 */
@Service
public class PageMetaServiceImpl extends BaseServiceImpl<PageMetaMapper, PageMeta> implements PageMetaService {
    @Autowired
    private PageMetaMapper pageMetaMapper;
    @Autowired
    private RedisClientService redisClientService;
    @Override

    protected PageMetaMapper mapper() {
        return pageMetaMapper;
    }

    @Override
    protected PageMeta defaultModel() {
        return new PageMeta();
    }

    @Override
    
    public int save(PageMeta pageMeta) {
        return super.save(pageMeta);
    }

    @Override
    
    public int del(String Id) {
        return super.del(Id);
    }

    @Override
    
    public Page<PageMeta> getPages(Page<PageMeta> page) {
        return super.getPages(page);
    }

    @Override
    
    public int edit(PageMeta pageMeta) {
        return super.edit(pageMeta);
    }

    @Override
    
    public int updateScript(String scripts, String id) {
        PageMeta pageMeta = pageMetaMapper.selectByPrimaryKey(id);
        if(pageMeta==null)
            throw new BussinessException("编码不存在");
        Assert.notEmpty(scripts,"脚本不能为空");
        redisClientService.hashPut("page.param."+pageMeta.getBizType(),pageMeta.getPageCode(),scripts);
        return pageMetaMapper.updateScript(scripts,id);
    }

    @Override
    
    public List<PageMeta> queryByBizTypeAndCode(String bizType, String pageCode) {
//        Object o = redisClientService.hashGet("page.param."+bizType,pageCode);
//        if(o!=null){
//            PageMeta  pageMeta = new PageMeta();
//            pageMeta.setScripts(o.toString());
//            List list = new ArrayList<>();
//            list.add(pageMeta);
//            return list;
//        }
        return pageMetaMapper.queryByBizTypeAndCode(bizType,pageCode);
    }

    @Override
    public String getScript(String bizType, String pageCode) {
        Object o = redisClientService.hashGet("page.param."+bizType,pageCode);
        if(o!=null){
            return o.toString();
        }
         List<PageMeta> list =  pageMetaMapper.queryByBizTypeAndCode(bizType,pageCode);
        if(list==null || list.size()==0)
            return null;
        return list.get(0).getScripts();
    }

    @Override
    
    public PageMeta getScriptById(String data) {
        return pageMetaMapper.selectByPrimaryKey(data);
    }

    @Override
    
    public List<PageMeta> queryByBizType(String bizType) {
        return pageMetaMapper.queryByBizType(bizType);
    }

}
