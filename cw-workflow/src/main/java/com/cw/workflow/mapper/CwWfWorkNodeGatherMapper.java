package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwWfWorkApprove;
import com.cw.workflow.model.CwWfWorkNodeGather;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwWfWorkNodeGatherMapper  extends BaseMapper<CwWfWorkNodeGather> {
}