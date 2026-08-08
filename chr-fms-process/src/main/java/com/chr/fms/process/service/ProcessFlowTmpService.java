package com.chr.fms.process.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.chr.fms.process.dto.AgreeProcessApprovalDto;
import com.chr.fms.process.dto.BizApprovalUserDto;
import com.chr.fms.process.entity.ProcessFlowTmp;
import com.chr.fms.process.entity.ProcessFlowView;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/24 14:19
 * VERSION 1.0
 */
public interface ProcessFlowTmpService extends BaseService<ProcessFlowTmp> {
    int saveFlow(ProcessFlowTmp processFlow,String productType);
    List<ProcessFlowView> selectByCellTypeId(String cellTypeId);
    Result<Integer> submitProcessApproval(BizApprovalUserDto bizApprovalUserDto);
    ProcessFlowTmp getProcessFlowTmpById(String id);
    Result<Integer> agreeProcessApproval(AgreeProcessApprovalDto dto);
    Result<Integer> cancelProcessFlowChange(AgreeProcessApprovalDto dto);

}
