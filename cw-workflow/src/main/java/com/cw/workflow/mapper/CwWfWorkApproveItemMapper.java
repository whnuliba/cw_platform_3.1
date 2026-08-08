package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwWfDocApproveArch;
import com.cw.workflow.model.CwWfWorkApproveItem;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwWfWorkApproveItemMapper  extends BaseMapper<CwWfWorkApproveItem> {
    CwWfWorkApproveItem selectByPrimaryKey(String id);
}