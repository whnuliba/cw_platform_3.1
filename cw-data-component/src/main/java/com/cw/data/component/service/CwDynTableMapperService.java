package com.cw.data.component.service;

import com.chr.common.result.Result;
import com.cw.base.service.BaseComponentService;
import com.cw.data.component.model.CwDynTableMapper;

import java.util.Map;

/**
 * @Author: wanghao
 * @Description: CwDynTableMapperService
 * @Date: Create in 8:24 2024/1/5
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface CwDynTableMapperService extends BaseComponentService<CwDynTableMapper> {
    Result refreshCache(Map<String,Object> data);
    Result pullScriptByMapper(String mapperName,String bizCode);
    Result pullScript(String mapperName,String bizCode);
}
