package com.chr.fms.process.mapper;

import com.chr.base.BaseMapper;
import com.chr.fms.process.entity.BusinessApprovalUser;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface BusinessApprovalUserMapper extends BaseMapper<BusinessApprovalUser> {
    List<BusinessApprovalUser> selectByBizId(String bizId);
    List<BusinessApprovalUser> selectByBizCode(String bizId);
    BusinessApprovalUser selectByBizIdAndUserId(String bizId,String userId);
}