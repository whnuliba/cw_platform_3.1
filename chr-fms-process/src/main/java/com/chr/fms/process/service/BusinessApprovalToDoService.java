package com.chr.fms.process.service;

import com.chr.base.BaseService;
import com.chr.fms.process.entity.BusinessApprovalToDo;

/**
 * @author wanghao
 * @date 2021/8/26 16:36
 * VERSION 1.0
 */
public interface BusinessApprovalToDoService extends BaseService<BusinessApprovalToDo> {
    int updateToDoState(String id, Integer status,Integer state);

}
