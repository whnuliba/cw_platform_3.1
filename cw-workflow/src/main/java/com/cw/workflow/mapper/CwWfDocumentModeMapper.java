package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwWfDocumentMode;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwWfDocumentModeMapper  extends BaseMapper<CwWfDocumentMode> {
    CwWfDocumentMode selectByPrimaryKey(String id);
    int updateByPrimaryKeyWithBLOBs(CwWfDocumentMode record);
    CwWfDocumentMode selectByDocNo(String docNo);
    int updateGraphScript(String graphScript,String id);

}