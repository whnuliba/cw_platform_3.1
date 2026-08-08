package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwWfWorkNodeCondition;
import com.cw.workflow.model.CwWfWorkNodeLinks;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CwWfWorkNodeConditionMapper extends BaseMapper<CwWfWorkNodeCondition> {

    int deleteByNodeId(String nodeId);
    int batchInsert(List<CwWfWorkNodeCondition> list);

    int batchInsertLinks(List<CwWfWorkNodeLinks> list);
    int deleteByWfId(String wfId);
    int deleteLinksByWfId(String wfId);

    List<CwWfWorkNodeCondition> selectByWfId(String wfId);
    List<CwWfWorkNodeCondition>  selectByNodeId(String nodeId);
    List<CwWfWorkNodeLinks> selectLinksByNodeId(String nodeId);
}