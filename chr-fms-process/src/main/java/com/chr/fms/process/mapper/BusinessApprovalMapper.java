package com.chr.fms.process.mapper;

import com.chr.base.BaseMapper;
import com.chr.fms.process.entity.BusinessApproval;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface BusinessApprovalMapper  extends BaseMapper<BusinessApproval> {
    BusinessApproval selectByBizCode(String bizCode);
}