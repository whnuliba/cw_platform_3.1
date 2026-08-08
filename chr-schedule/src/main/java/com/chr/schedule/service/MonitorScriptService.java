package com.chr.schedule.service;

import com.chr.base.BaseService;
import com.chr.schedule.entity.MonitorScript;

/**
 * @Class MonitorScriptService
 * @author: wanghao
 * @Date:2022/4/3 11:23
 * @Version 1.0
 */
public interface MonitorScriptService extends BaseService<MonitorScript> {
    String selectScriptById(String id);
}
