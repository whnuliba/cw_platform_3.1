package com.chr.fms.process.service.impl;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseSerialIdServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.*;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.fms.process.ProcessConstant;
import com.chr.fms.process.dto.AgreeProcessApprovalDto;
import com.chr.fms.process.dto.BizApprovalUserDto;
import com.chr.fms.process.dto.ProcessDtsDto;
import com.chr.fms.process.entity.*;
import com.chr.fms.process.mapper.*;
import com.chr.fms.process.service.BusinessApprovalService;
import com.chr.fms.process.service.BusinessApprovalToDoService;
import com.chr.fms.process.service.OrderNoGeneratorService;
import com.chr.fms.process.service.ProcessFlowTmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/8/24 14:20
 * VERSION 1.0
 */
@Service
public class ProcessFlowTmpServiceImpl  extends BaseSerialIdServiceImpl<ProcessFlowTmpMapper, ProcessFlowTmp> implements ProcessFlowTmpService {
    @Autowired
    private ProcessFlowTmpMapper processFlowTmpMapper;
    @Autowired
    private ProcessFlowMapper processFlowMapper;

    @Autowired
    private ProcessFlowHisMapper processFlowHisMapper;

    @Autowired
    private OrderNoGeneratorService orderNoGeneratorService;
    @Autowired
    private ProcessFlowViewMapper processFlowViewMapper;
    @Autowired
    private ProcessFlowDetailsTmpMapper processFlowDetailsTmpMapper;
    @Autowired
    private ProcessDetailsTmpMapper processDetailsTmpMapper;

    @Autowired
    private ProcessDetailsMapper processDetailsMapper;

    @Autowired
    private ProcessDetailsHisMapper processDetailsHisMapper;

    @Autowired
    private ProcessFlowDetailsMapper processFlowDetailsMapper;

    @Autowired
    private ProcessFlowDetailsHisMapper processFlowDetailsHisMapper;

    @Autowired
    private BusinessApprovalService businessApprovalService;
    @Autowired
    private BusinessApprovalToDoService businessApprovalToDoService;
    @Override
    protected ProcessFlowTmpMapper mapper() {
        return processFlowTmpMapper;
    }
    @Override
    protected ProcessFlowTmp defaultModel() {
        return new ProcessFlowTmp();
    }

    @Override
    public Page<ProcessFlowTmp> getPages(Page<ProcessFlowTmp> page) {
        ProcessFlowTmp processFlowTmp = page.getRequestData();
        String userName = CurrentUserHolder.getCurrentUser().toString();
        processFlowTmp.setCreateUser(userName);
        return super.getPages(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int saveFlow(ProcessFlowTmp processFlow,String productType) {
        if(processFlow == null )
            throw  new BussinessException(ErrorCode.PARAMETER_NULL);
        //判断是新增还是修改
        //1 新增
        String cellTye =processFlow.getCellType();
        productType = StringUtil.isNoneEmpty(productType)?productType:processFlow.getCellId();
        String cellId =StringUtil.isNoneEmpty(productType)?productType:processFlow.getCellId();
        if(!StringUtil.isNoneEmpty(processFlow.getId())){
            if(!StringUtils.hasText(cellTye) &&!StringUtils.hasText(cellId) )
                throw  new BussinessException(ErrorCode.PARAMETER_NULL);
            //校验当前流程是否已经存在
            ProcessFlow pfCode =  processFlowMapper.selectByFlowCode(processFlow.getFlowCode());
            if(null !=pfCode)
                throw  new BussinessException(MessageFormat.format("当前流程编码{0}已经存在",processFlow.getFlowCode()));
            pfCode = processFlowTmpMapper.selectByFlowCode(processFlow.getFlowCode());
            if(null !=pfCode)
                throw  new BussinessException(MessageFormat.format("当前流程编码{0}已经存在",processFlow.getFlowCode()));
            // CellMainData cmd = cellMainDataMapper.selectByPrimaryKey(cellId);
            Assert.notEmpty(productType,MessageFormat.format("当前提交的流程中没有找到指定的电芯型号{0}，请先维护电芯型号",cellTye));
//            if(!StringUtils.hasText(processFlow.getId()))
//                throw  new BussinessException(MessageFormat.format("当前提交的流程中没有找到指定的电芯型号{0}，请先维护电芯型号",cellTye));
            // 判断当前电芯型号是否已经存在流程
            ProcessFlow  pf =  processFlowTmpMapper.selectByCellTypeId(productType,processFlow.getFlowType());
            if( pf!=null){
                throw  new BussinessException(MessageFormat.format("当前提交的电芯型号{0}已经存在启用的流程，不能再创建流程",cellTye));
            }
            pf =  processFlowMapper.selectByCellTypeId(productType,processFlow.getFlowType());
            if( pf!=null){
                throw  new BussinessException(MessageFormat.format("当前提交的电芯型号{0}已经存在启用的流程，不能再创建流程",cellTye));
            }
            //初始化化版本号
            Result<String> rs =  orderNoGeneratorService.generatorNo(ProcessConstant.FLOW_VERSION_NO,null,null);
            if(!rs.isSuccess())
                throw  new BussinessException(MessageFormat.format("{0}版本号初始化错误",processFlow.getFlowCode()));
            processFlow.setFlowVersion(rs.getData());
            processFlow.setStatus(Constant.ApprovalStatus.SAVE.getValue());
            processFlow.setChangeType(Constant.ProcessChangeTypes.NEW.getValue());
            return super.save(processFlow);
        }
        if(processFlow.getUseState()== Constant.UseStates.EFFECTIVE.getValue()){
            ProcessFlow pf =  processFlowTmpMapper.selectByPrimaryKey(processFlow.getId());
            ProcessFlow pf1 =  processFlowTmpMapper.selectByCellTypeId(pf.getCellId(),processFlow.getFlowType());
            if( pf.getUseState()== Constant.UseStates.INVALID.getValue() && pf1!=null){
                throw  new BussinessException(MessageFormat.format("当前提交的电芯型号{0}已经存在启用的流程，不能再启用流程",pf.getCellType()));
            }
        }
        //2修改
        return super.save(processFlow);
    }

    @Override
    public List<ProcessFlowView> selectByCellTypeId(String cellTypeId) {
        return processFlowViewMapper.selectTmpByCellTypeId(cellTypeId, Constant.RequestProcessStates.NORMAL.getValue());
    }

    /**
     * wanghao
     * 判断当前流程是否已经存在，如存在，判断是否有需要配置的工艺参数，都满足条件后可发起审批
     * @param bizApprovalUserDto
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public Result<Integer> submitProcessApproval(BizApprovalUserDto bizApprovalUserDto) {
        List<ProcessDtsDto> processFlows =  processFlowDetailsTmpMapper.queryProcessFlowDtsByProcessId(bizApprovalUserDto.getBizId());
        if(processFlows ==null || processFlows.size()==0)
            throw new BussinessException(ProcessConstant.FMS_EXCE_PROCESS_FLOW_NOT_PROCESS);
        List<String> flowDtIds =  processFlows.stream().filter(c->c.getTemplate() !=null && !"".equals(c.getTemplate())).map(c->c.getId()).collect(Collectors.toList());
        if(null!=flowDtIds && flowDtIds.size()>0){
            for (String fid : flowDtIds ){
                ProcessDetailsTmp processDetailsTmps =processDetailsTmpMapper.selectByFlowDtId(fid);
                if(null==processDetailsTmps)
                    return Result.ok(false,"当前流程存在未配置的参数，请检查");
            }
        }
        //获取审批业务数据
        BusinessApproval businessApproval =businessApprovalService.selectByBizCode(bizApprovalUserDto.getBizCode());
        if(null ==businessApproval)
            return Result.ok(false,"业务编码是"+bizApprovalUserDto.getBizCode()+"的审批类型不存在");
        //发起审批流
        int i =  processFlowTmpMapper.updateProcessApprovalState(bizApprovalUserDto.getBizId(),Constant.ApprovalStatus.APPROVAL.getValue(),bizApprovalUserDto.getCurrentState());
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        //发起创建审批流
        BusinessApprovalToDo approvalToDo = new BusinessApprovalToDo();
        approvalToDo.setBizId(businessApproval.getId());
        approvalToDo.setUserId(bizApprovalUserDto.getUserId());
        approvalToDo.setUri(bizApprovalUserDto.getUrl());
        approvalToDo.setBizName(businessApproval.getBizName());
        approvalToDo.setSourceId(bizApprovalUserDto.getBizId());
        approvalToDo.setUri(bizApprovalUserDto.getModel());
        approvalToDo.setStatus(Constant.ApprovalStatus.WAIT.getValue());
        i=businessApprovalToDoService.save(approvalToDo);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return Result.ok(true);
    }

    @Override
    public ProcessFlowTmp getProcessFlowTmpById(String id) {
        return processFlowTmpMapper.selectByPrimaryKey(id);
    }

    /**
     * @DESCROPTION 王浩
     * @Date 2021-08-29 17:09
     *  dto.bizId 审批流程ID
     *  dto.flowId 工艺流程ID
     *  dto.status 审批状态，同意或退回
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public Result<Integer> agreeProcessApproval(AgreeProcessApprovalDto dto) {
        String bizId =dto.getBizId();
        String flowId= dto.getFlowId();
        Integer status = dto.getStatus();
        if(!StringUtil.isNoneEmpty(flowId) || !StringUtil.isNoneEmpty(flowId) ||null==status )
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        int i= 0;
        ProcessFlowTmp  processFlowTmp =processFlowTmpMapper.selectByPrimaryKey(flowId);
        //先更新审批状态
        i=businessApprovalToDoService.updateToDoState(bizId,status,Constant.ApprovalStatus.WAIT.getValue());
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        if(status==Constant.ApprovalStatus.RETURN.getValue()){
            i =  processFlowTmpMapper.updateProcessApprovalState(flowId,status,processFlowTmp.getStatus());
            if(i<=0)
                throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
            return Result.ok(true);
        }
        //获取审批的原始数据
        int changeType =processFlowTmp.getChangeType();
        List<ProcessFlowDetailsTmp> processFlowDetailsTmps = processFlowDetailsTmpMapper.queryFlowDtsByFlowId(flowId);
        List<String> dids= processFlowDetailsTmps.stream().map(c->c.getId()).collect(Collectors.toList());
        List<ProcessDetailsTmp> processDetailsTmps =processDetailsTmpMapper.queryProcessDtsByFlowDtsId(dids);
        String processFlowTmpStr = JSON.toJSONString(processFlowTmp);
        ProcessFlow processFlow = JSON.parseObject(processFlowTmpStr,ProcessFlow.class);

        processFlow.setStatus(Constant.ApprovalStatus.COMPLETE.getValue());
        processFlow.setChangeType(Constant.ProcessChangeTypes.NEW.getValue());
        ProcessFlow  oldprocessFlow =processFlowMapper.selectByPrimaryKey(flowId);
        List<String>  olddids= null;
        //只要不等于新增，全部备份到历史表，备份整个工艺全部备份
        if(changeType!=Constant.ProcessChangeTypes.NEW.getValue()){
            //获取历史版本
            String oldid =BaseUtil.getId();
            ProcessFlowHis processFlowHis =new ProcessFlowHis();
            processFlowHis.setCellId(oldprocessFlow.getCellId());
            processFlowHis.setCellType(oldprocessFlow.getCellType());
            processFlowHis.setChangeType(oldprocessFlow.getChangeType());
            processFlowHis.setFlowCode(oldprocessFlow.getFlowCode());
            processFlowHis.setFlowName(oldprocessFlow.getFlowName());
            processFlowHis.setFlowVersion(oldprocessFlow.getFlowVersion());
            processFlowHis.setUseState(oldprocessFlow.getUseState());
            processFlowHis.setCreateDate(oldprocessFlow.getCreateDate());
            processFlowHis.setCreateTime(oldprocessFlow.getCreateTime());
            processFlowHis.setCreateUser(oldprocessFlow.getCreateUser());
            processFlowHis.setFlowType(oldprocessFlow.getFlowType());
            processFlowHis.setLastModifyTime(oldprocessFlow.getLastModifyTime());
            processFlowHis.setGraph(oldprocessFlow.getGraph());
            processFlowHis.setId(oldprocessFlow.getId());
            processFlowHis.setLastModifyUser(oldprocessFlow.getLastModifyUser());
            List<ProcessFlowDetails>  oldprocessFlowDetailss = processFlowDetailsMapper.queryFlowDtsByFlowId(flowId);
            olddids=  oldprocessFlowDetailss.stream().map(c->c.getId()).collect(Collectors.toList());
            List<ProcessDetails>  oldprocessDetailsTs =processDetailsMapper.queryProcessDtsByFlowDtsId(olddids);
            //删除原版本号
            String hedHisId =BaseUtil.getId();
            processFlowHis.setId(hedHisId);
            processFlowHis.setStatus(Constant.ApprovalStatus.ARCHIVE.getValue());
            i=processFlowHisMapper.insert(processFlowHis);
            if(i<=0)
                throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);

            //重新定义ID
            for(ProcessFlowDetails _processFlowDetails :oldprocessFlowDetailss){
                _processFlowDetails.setFlowId(hedHisId);
                String hisId = BaseUtil.getId();
                String sId =_processFlowDetails.getId();
                _processFlowDetails.setId(hisId);
                Optional<ProcessDetails> processDetails1 = oldprocessDetailsTs.stream().filter(c->c.getFlowDtId().equals(sId)).findFirst();
                if(null!=processDetails1 && processDetails1.isPresent())
                {
                    ProcessDetails _processDtsHis = processDetails1.get();
                    _processDtsHis.setFlowDtId(hisId);
                }
            }

            i=processFlowDetailsHisMapper.insertBatch(oldprocessFlowDetailss);
            if(i<=0)
                throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
            i = processDetailsHisMapper.insertBatch(oldprocessDetailsTs);
            if(i<=0)
                throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        }
        //删除历史,//若变更的只是参数，需要跟新流程的版本号和参数的值,流程变更，全部更新
        if(processFlowTmp.getChangeType()== Constant.ProcessChangeTypes.FLOW.getValue()
                ||processFlowTmp.getChangeType()== Constant.ProcessChangeTypes.PARAM.getValue()
                ||processFlowTmp.getChangeType()== Constant.ProcessChangeTypes.DELETE.getValue()){
            if(processDetailsTmps==null || processDetailsTmps.size()==0)
                throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
            i= processFlowMapper.deleteByPrimaryKey(flowId);
            if(i<=0)
                throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
            if(processFlowTmp.getChangeType()!= Constant.ProcessChangeTypes.PARAM.getValue()){

                List<ProcessFlowDetails> flowDetails = processFlowDetailsMapper.queryFlowDtsByFlowId(flowId);
                List<String> pdId = flowDetails.stream().map(c->c.getId()).collect(Collectors.toList());
                i=processFlowDetailsMapper.deleteByFlowId(flowId);
                if(i<=0)
                    throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
                //删除和流程变更需要特殊处理掉参数
                processDetailsMapper.deleteProcessDtsByFlowDtsId(pdId);
            }
            if(processFlowTmp.getChangeType()== Constant.ProcessChangeTypes.PARAM.getValue()){
                i= processDetailsMapper.deleteProcessDtsByFlowDtsId(dids);
                if(i<=0)
                    throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
            }
        }
        //若是删除，正式流程不需要写入 直接删掉即可
        if(processFlowTmp.getChangeType()!= Constant.ProcessChangeTypes.DELETE.getValue()){
            i=processFlowMapper.insert(processFlow);
            if(i<=0)
                throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);

            List<ProcessFlowDetails> processFlowDetailsList =new ArrayList<>();
            for(ProcessFlowDetailsTmp p :processFlowDetailsTmps){
                ProcessFlowDetails pf = p;
                processFlowDetailsList.add(pf);
            }
            //只有参数变更是不需要变更流程表
            if(processFlowTmp.getChangeType()!= Constant.ProcessChangeTypes.PARAM.getValue()) {
                i = processFlowDetailsMapper.insertBatch(processFlowDetailsList);
                if (i <= 0)
                    throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
            }
            List<ProcessDetails> processDetailsList = new ArrayList<>();
            for(ProcessDetails p :processDetailsTmps){
                ProcessDetails pf = p;
                processDetailsList.add(pf);
            }
            i = processDetailsMapper.insertBatch(processDetailsList);
            if(i<=0)
                throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        }
        //删除审批的原始数据
        i= processFlowTmpMapper.deleteByPrimaryKey(flowId);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        i=processFlowDetailsTmpMapper.deleteByFlowId(flowId);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);

        i= processDetailsTmpMapper.deleteProcessDtsByFlowDtsId(dids);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return Result.ok(true);
    }
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    @Override
    public Result<Integer> cancelProcessFlowChange(AgreeProcessApprovalDto dto) {
        if(dto.getStatus() != Constant.ApprovalStatus.CHANGE.getValue() && dto.getStatus() != Constant.ApprovalStatus.RETURN.getValue())
            return Result.ok(false,"当前流程不是变更得状态，无法取消");
        //删除临时信息
        //删除审批的原始数据
        List<ProcessFlowDetailsTmp> processFlowDetailsTmps = processFlowDetailsTmpMapper.queryFlowDtsByFlowId(dto.getFlowId());
        List<String> dids= processFlowDetailsTmps.stream().map(c->c.getId()).collect(Collectors.toList());
        int i = 0;
        i= processFlowTmpMapper.deleteByPrimaryKey(dto.getFlowId());
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        i=processFlowDetailsTmpMapper.deleteByFlowId(dto.getFlowId());
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        i= processDetailsTmpMapper.deleteProcessDtsByFlowDtsId(dids);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        //回滚工艺状态
        i = processFlowMapper.updateProcessFlowStatusById(dto.getFlowId(), Constant.ProcessChangeTypes.NEW.getValue(), Constant.ApprovalStatus.COMPLETE.getValue());
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int del(String Id) {
        Integer i = processFlowDetailsTmpMapper.queryFlowDtsCountByProcessId(Id);
        if(i>0)
            throw new BussinessException(ErrorCode.PROCESS_FLOW_DTS_IS_NOT_NULL);
        processFlowMapper.updateProcessFlowStatusById(Id, Constant.ProcessChangeTypes.NEW.getValue(), Constant.ApprovalStatus.COMPLETE.getValue());
        i = super.del(Id);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return i;
    }

}
