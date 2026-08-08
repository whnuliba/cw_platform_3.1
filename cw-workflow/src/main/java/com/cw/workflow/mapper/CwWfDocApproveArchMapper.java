package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwWfDocApproveArch;
import com.cw.workflow.model.CwWfDocApproveCrt;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwWfDocApproveArchMapper  extends BaseMapper<CwWfDocApproveArch> {
    int updateByPrimaryKeyWithBLOBs(CwWfDocApproveArch record);
}