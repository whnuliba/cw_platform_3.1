package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwWfWorkNodeGather;
import com.cw.workflow.model.CwWfWorkNodeItem;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CwWfWorkNodeItemMapper  extends BaseMapper<CwWfWorkNodeItem> {
    int updateByPrimaryKeyWithBLOBs(CwWfWorkNodeItem record);
    CwWfWorkNodeItem selectStartNode(String wfId,String start);

    List<CwWfWorkNodeItem> selectNodeByPreNode(String wfId,String id);

    List<CwWfWorkNodeItem> selectByWfId(String wfId);

    List<CwWfWorkNodeItem> selectByWfIdAndNode(String wfId,List<String> list);
    int deleteByIds(List<String> list);

    int deleteByWfId(String wfId);

    int batchInsert(List<CwWfWorkNodeItem> list);

    List<CwWfWorkNodeItem> selectByIds(List<String> list);
}