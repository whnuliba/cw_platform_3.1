package com.cw.data.component.service;

import com.chr.common.result.Result;
import com.cw.base.eo.SqlInsert;
import com.cw.base.service.BaseComponentService;
import com.cw.data.component.model.CwDynTableDatasource;
/**
 * @Author: wanghao
 * @Description: CwDynTableDatasourceService
 * @Date: Create in 13:02 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface CwDynTableDatasourceService extends BaseComponentService<CwDynTableDatasource> {
  Result createDataSourceAndDb(SqlInsert insert);
}
