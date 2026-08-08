package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.BusinessApprovalToDo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface BusinessApprovalToDoMapper extends BaseMapper<BusinessApprovalToDo> {
    int updateToDoState(@Param("id") String id,@Param("status") Integer status,@Param("state") Integer state);
}