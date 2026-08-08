package com.chr.schedule.service;

import com.chr.base.BaseService;
import com.chr.schedule.entity.DataSourceConf;
import com.chr.schedule.entity.ReportMeta;

import java.util.List;

/**
 * @Class DataSourceConfService
 * @author: wanghao
 * @Date:2022/3/29 9:51
 * @Version 1.0
 */
public interface DataSourceConfService extends BaseService<DataSourceConf> {
    public DataSourceConf getScriptById(String data);
    int updateScript(String scripts,String id);
    List<DataSourceConf> selectByDsCode(String dsCode);


}
