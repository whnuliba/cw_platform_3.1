package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwWfWorkApprove;
import com.cw.workflow.model.CwWfWorkApproveItem;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Mapper
@Repository
public interface CwWfWorkApproveMapper   extends BaseMapper<CwWfWorkApprove> {
    int updateByPrimaryKeyWithBLOBs(CwWfWorkApprove record);
    List<CwWfWorkApprove> selectByUserAndDocId(String currUser, String docId);

    List<CwWfWorkApprove> selectByUserAndDocIdAndWtState(String currUser, String docId,String wtState);
    int updateWtState(String wtState, String id,String reSubmit, String lastModifyUser, Date lastModifyTime,String approveOpinion,String approveDetails);
    List<CwWfWorkApprove> selectByDocId(String docId);
    int queryCountWaitByUser(String currUser,String wtState);

    List<CwWfWorkApprove>  selectByDocIdAndNodeUser(List<String> list ,String docId,String nodeId);

    int batchInsert(List<CwWfWorkApprove> list);
}