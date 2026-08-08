package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.BusinessApprovalToDo;
import org.apache.ibatis.annotations.Param;

/**
 * @author wanghao
 * @date 2021/8/26 16:36
 * VERSION 1.0
 */
public interface BusinessApprovalToDoService extends BaseService<BusinessApprovalToDo> {
    int updateToDoState(String id, Integer status,Integer state);

}
