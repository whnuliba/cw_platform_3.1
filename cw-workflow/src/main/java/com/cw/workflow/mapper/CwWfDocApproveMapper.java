package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwWfDocApprove;
import com.cw.workflow.model.CwWfDocApproveArch;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Mapper
@Repository
public interface CwWfDocApproveMapper extends BaseMapper<CwWfDocApprove> {
    int updateByPrimaryKeyWithBLOBs(CwWfDocApprove record);

    int updateApproveState(String approveState, String id,String reSubmit
            ,String nextNodeId
            ,String nextWorkId
            , String lastModifyUser, Date lastModifyTime);

    CwWfDocApprove selectByDocNo(String docNo);
    int updateDocScript(String docNo,String docScript,String approveState,String lastModifyUser, Date lastModifyTime);

    int updateDocScriptById(String docScript,String id);
}