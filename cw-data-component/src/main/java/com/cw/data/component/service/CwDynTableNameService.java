package com.cw.data.component.service;


import com.chr.common.result.Result;
import com.cw.base.service.BaseComponentService;
import com.cw.data.component.model.CwDynTableName;

/**
 * @Author: wanghao
 * @Description: CwDynTableNameService
 * @Date: Create in 12:44 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface CwDynTableNameService  extends BaseComponentService<CwDynTableName> {
    Result synchronizationColumn(String ds,String db,String tableName,String comment);
    Result synchronizationDbColumn(String ds,String db,String tableName);
    Result createViewScript(String projectPath,String ds,String db,String tableName);

}
