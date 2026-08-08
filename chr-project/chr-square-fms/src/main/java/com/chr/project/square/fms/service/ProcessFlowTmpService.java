package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.AgreeProcessApprovalDto;
import com.chr.project.square.fms.dto.BizApprovalUserDto;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.fms.entity.ProcessFlowTmp;
import com.chr.project.square.fms.entity.ProcessFlowView;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/24 14:19
 * VERSION 1.0
 */
public interface ProcessFlowTmpService extends BaseService<ProcessFlowTmp> {
    int saveFlow(ProcessFlowTmp processFlow);
    List<ProcessFlowView> selectByCellTypeId(Long cellTypeId);
    Result<Integer> submitProcessApproval(BizApprovalUserDto bizApprovalUserDto);
    ProcessFlowTmp getProcessFlowTmpById(String id);
    Result<Integer> agreeProcessApproval(AgreeProcessApprovalDto dto);
    Result<Integer> cancelProcessFlowChange(AgreeProcessApprovalDto dto);

}
