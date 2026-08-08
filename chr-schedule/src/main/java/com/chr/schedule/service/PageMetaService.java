package com.chr.schedule.service;

import com.chr.base.BaseService;
import com.chr.schedule.entity.PageMeta;
import com.chr.schedule.entity.ReportMeta;

import java.util.List;

/**
 * @Class PageMetaService
 * @author: wanghao
 * @Date:2022/4/24 10:37
 * @Version 1.0
 */
public interface PageMetaService  extends BaseService<PageMeta> {
    int updateScript(String scripts,String id);
    List<PageMeta> queryByBizTypeAndCode(String bizType, String pageCode);

    String getScript(String bizType, String pageCode);
    public PageMeta getScriptById(String data);

    List<PageMeta> queryByBizType(String bizType);

}
