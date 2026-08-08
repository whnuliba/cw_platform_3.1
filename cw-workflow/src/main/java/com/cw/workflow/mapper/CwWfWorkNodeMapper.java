package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwWfWorkNode;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwWfWorkNodeMapper  extends BaseMapper<CwWfWorkNode> {
    int updateByPrimaryKeyWithBLOBs(CwWfWorkNode record);
}