package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.BusinessApproval;
import com.chr.project.square.fms.entity.BusinessApprovalUser;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/24 16:55
 * VERSION 1.0
 */
public interface BusinessApprovalService  extends BaseService<BusinessApproval> {
    List<BusinessApprovalUser> selectByBizId(String bizId);
    int addApprovalUser(BusinessApprovalUser businessApprovalUser);
    int delApprovalUser(String id);
    BusinessApproval selectByBizCode(String bizCode);

}
