package com.cw.data.component.service;

import com.chr.common.result.Result;
import com.cw.base.service.BaseComponentService;
import com.cw.data.component.model.CwBizDefinedRelation;

/**
 * @Author: wanghao
 * @Description: CwBizDefinedRelationService
 * @Date: Create in 18:46 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface CwBizDefinedRelationService extends BaseComponentService<CwBizDefinedRelation> {
    Result createRelationTree();

    Result queryRelationTreeByBiz(String defCode,String bizCode);

    Result createPageView(String ds,String relaxCode,String menuGroup,String orgCode);
}
