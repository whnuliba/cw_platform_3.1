package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.ProcessDetailsDto;
import com.chr.project.square.fms.dto.RequestProcessDto;
import com.chr.project.square.fms.dto.RequestMultiProcessReturnDto;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.fms.entity.ProcessFlowView;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:19
 * VERSION 1.0
 */
public interface ProcessFlowService extends BaseService<ProcessFlow> {
    int saveFlow(ProcessFlow processFlow);
    List<ProcessFlowView> selectByCellTypeId(Long cellTypeId);

    Result<Integer> paramChangeApply(String flowDtId,Integer changeType);
    Result<Integer> flowChangeApply(String flowId,Integer changeType);
    Result<Integer> flowDeleteApply(String flowId,Integer changeType);
    Result<String> findProcessContentByFlow(RequestProcessDto requestProcessDto);
    Result<ProcessFlow>  findProcessFlowCellType(String cellType,Integer flowType);
    /**
     *
     * @param cellTypeId 电芯类型
     * @param curProcess 当前工序
     * @return
     */
    Result<ProcessFlowView> getNextProcess(String cellTypeId,String curProcess);

    /**
     * 获取工序流程
     * @param cellTypeId
     * @return
     */
    Result<List<ProcessFlowView>> getProcessFlows(Long cellTypeId);
    public Result<List<ProcessFlowView>> getProcessFlows(String cellType);

    Result<ProcessFlowView> getNextProcess(List<ProcessFlowView> flows,String curProcess);

    /**
     * 获取多工序参数 比如查询静置时间可以一次查询高温1，2 常温1，2，3
     */

    Result<List<ProcessDetailsDto>> findMultiProcessContent(RequestMultiProcessReturnDto requestStandTimeReturnDto);

}
