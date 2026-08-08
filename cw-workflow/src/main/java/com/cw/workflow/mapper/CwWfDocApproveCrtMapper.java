package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwWfDocApproveCrt;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwWfDocApproveCrtMapper extends BaseMapper<CwWfDocApproveCrt> {
    int updateByPrimaryKeyWithBLOBs(CwWfDocApproveCrt record);
}