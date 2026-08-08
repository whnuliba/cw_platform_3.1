package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.*;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.sso.entity.Department;
import com.chr.sso.entity.UserInfo;
import com.chr.sso.utils.SSOUtils;
import com.cw.workflow.WfConstants;
import com.cw.workflow.dto.ApproveDto;
import com.cw.workflow.mapper.*;
import com.cw.workflow.model.*;
import com.cw.workflow.service.CwWfWorkApproveService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: wanghao
 * @Description: CwWfWorkApproveServiceImpl
 * @Date: Create in 9:25 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwWfWorkApproveServiceImpl extends BaseServiceImpl<CwWfWorkApproveMapper, CwWfWorkApprove> implements CwWfWorkApproveService {
    @Autowired
    private CwWfWorkApproveMapper cwWfWorkApproveMapper;
    @Autowired
    private CwWfDocApproveMapper cwWfDocApproveMapper;
    @Autowired
    private CwWfWorkNodeItemMapper cwWfWorkNodeItemMapper;
    @Autowired
    private CwWfDocumentModeMapper cwWfDocumentModeMapper;
    @Autowired
    private CwWfWorkNodeConditionMapper cwWfWorkNodeConditionMapper;

    @Override
    protected CwWfWorkApproveMapper mapper() {
        return cwWfWorkApproveMapper;
    }

    @Override
    protected CwWfWorkApprove defaultModel() {
        return new CwWfWorkApprove();
    }


    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED)
    public Result doApprove(CwWfWorkApprove approve) {
        //检查当前人员的审批信息
        if (!StringUtil.isNoneEmpty(approve.getCurrUser()) || !StringUtil.isNoneEmpty(approve.getDocId()))
            throw new BussinessException("参数的审批用户和文档不能为空");
        List<CwWfWorkApprove> workApproves = cwWfWorkApproveMapper.selectByUserAndDocId(approve.getCurrUser(), approve.getDocId());
        if (workApproves.size() == 0)
            throw new BussinessException("当前没有待办事项");
        workApproves = workApproves.stream().filter(c -> WfConstants.wtStates.WAIT.getValue().equals(c.getWtState())).collect(Collectors.toList());
        CwWfWorkApprove workApprove = workApproves.get(0);
        String sourceId=workApprove.getId();
        if (!WfConstants.wtStates.WAIT.getValue().equals(workApprove.getWtState()))
            throw new BussinessException("当前流程不是待办状态");
        //查看是退回还是同意，若同意 就转入下一节点，退回就根据提示退回到root节点
        CwWfWorkNodeItem wfWorkNodeItem = cwWfWorkNodeItemMapper.selectByPrimaryKey(workApprove.getCurrNodeId());

        CwWfDocumentMode cwWfDocumentMode = cwWfDocumentModeMapper.selectByPrimaryKey(wfWorkNodeItem.getWfId());
        if (cwWfDocumentMode == null)
            throw new BussinessException("模板部存在，或该工厂下没有找到流程模板");

        CwWfDocApprove wfDocApprove = cwWfDocApproveMapper.selectByPrimaryKey(workApprove.getDocId());

        //获取请求工厂
        Object fcObj = CurrentFactoryHolder.getCurrentFactory();
        if (fcObj != null && StringUtil.isNoneEmpty(fcObj.toString())) {
            if (StringUtil.isNoneEmpty(cwWfDocumentMode.getFactoryNo()) && !cwWfDocumentMode.getFactoryNo().equals(fcObj.toString()))
                throw new BussinessException("当前流程模板不是该工厂指定的模板，请检查确认");
        }
        if (wfWorkNodeItem == null)
            throw new BussinessException("当前已经不存在流程节点，请联系系统管理员");
        //判断是否是最后一个节点，如是默认返回创建节点
        Assert.notEmpty(wfWorkNodeItem.getNextNodeId(), "下一个节点不能为空");
        //流程审批完成
        //判断是完成还是驳回
        String state = WfConstants.ApproveOpinion.REJECT.getValue().equals(approve.getApproveOpinion()) ?
                WfConstants.wtStates.REJECT.getValue() :
                WfConstants.wtStates.FINISHED.getValue();
        if (cwWfWorkApproveMapper.updateWtState(state, workApprove.getId()
                , approve.getReSubmit()
                , workApprove.getCurrUser()
                , new Date()
                , approve.getApproveOpinion()
                , approve.getApproveDetails()) <= 0)
            throw new BussinessException("更新待办状态失败");
        //判断是否时驳回
        if (WfConstants.ApproveOpinion.REJECT.getValue().equals(approve.getApproveOpinion())) {
            //驳回的业务处理逻辑，返回首节点
            //若是返回首节点
            String nextNodeId = wfWorkNodeItem.getId();
            String nextWorkId = workApprove.getId();
            if (cwWfDocApproveMapper.updateApproveState(WfConstants.ApproveStates.REJECT.getValue(), workApprove.getDocId()
                    , approve.getReSubmit()
                    , nextNodeId
                    , nextWorkId
                    , approve.getCurrUser(), new Date()) < 1) {
                throw new BussinessException("更新驳回状态失败");
            }
            //解决驳回的问题
            if (WfConstants.NodeTypes.GROUP.getValue().equals(wfWorkNodeItem.getNodeType())) {
                List<CwWfWorkApprove> approves = getWaitCountersign(wfDocApprove, approve, wfWorkNodeItem);
                if (approves.size() > 0) {
                    approves.forEach(c -> {
                        if (cwWfWorkApproveMapper.updateWtState(WfConstants.wtStates.REJECT.getValue(), c.getId()
                                , approve.getReSubmit()
                                , workApprove.getCurrUser()
                                , new Date()
                                , approve.getApproveOpinion()
                                , MessageFormat.format("当前已经被{0}驳回",approve.getApproveUsername())) <= 0)
                            throw new BussinessException("更新待办状态失败");
                    });
                }

            }
            workApprove.setApproveOpinion(WfConstants.ApproveOpinion.AGREE.getValue());
            workApprove.setHandler(WfConstants.ApproveStates.DOING.getValue());
            return Result.ok(workApprove);
        }

        //审批完结，当前节点和下一个节点一样时及最后一个节点，或者直接返回首节点
        //获取首节点
        CwWfWorkNodeItem wfWorkNodeItemStart = cwWfWorkNodeItemMapper.selectStartNode(wfDocApprove.getDocId(), WfConstants.StartNodes.Y.name());
        if (wfWorkNodeItemStart == null)
            throw new BussinessException("初始节点已经不存在了，请联系管理员");

        //edit by wanghao time 2024-05-20 20:21 解决流程在独立表单中的审批模式，不用把表单数据嵌入到字段脚本中
        //cwWfDocApproveMapper.updateDocScriptById(approve.getNodeParams(), workApprove.getDocId());

        //处理当前是会签节点
        if (WfConstants.NodeTypes.GROUP.getValue().equals(wfWorkNodeItem.getNodeType()) && isCompleteCountersign(wfDocApprove, approve, wfWorkNodeItem)) {
            return Result.ok(workApprove);
        }

        if (wfWorkNodeItem.getNextNodeId().equals(workApprove.getCurrNodeId()) || wfWorkNodeItemStart.getId().equals(wfWorkNodeItem.getNextNodeId())) {
            if (cwWfDocApproveMapper.updateApproveState(WfConstants.ApproveStates.COMPLETE.getValue(), workApprove.getDocId(), null, null, null, workApprove.getCurrUser(), new Date()) <= 0)
                throw new BussinessException("更新文档失败");
            workApprove.setApproveOpinion(WfConstants.ApproveOpinion.AGREE.getValue());
            workApprove.setHandler(WfConstants.ApproveStates.COMPLETE.getValue());
            return Result.ok(workApprove);
        }
        //若是判断节点  需要再次拿到下一个节点信息，主要设定一个特殊节点
        CwWfWorkNodeItem wfWorkNodeItemNext = null;
        if(approve.getNextNode()!=null){
            wfWorkNodeItemNext = cwWfWorkNodeItemMapper.selectByPrimaryKey(approve.getNextNode().getId());
        }else{
            wfWorkNodeItemNext = cwWfWorkNodeItemMapper.selectByPrimaryKey(wfWorkNodeItem.getNextNodeId());
        }
        if (wfWorkNodeItemNext == null)
            throw new BussinessException("下一个流程已经不存在流程节点，请联系系统管理员");

        //判断当前流程是否是条件节点
        if (StringUtil.isNoneEmpty(wfWorkNodeItemNext.getNodeType()) && WfConstants.NodeTypes.COND.getValue().equals(wfWorkNodeItemNext.getNodeType())) {
            wfWorkNodeItemNext.setNodeParams(approve.getNodeParams());
            wfWorkNodeItemNext = getNodeByExpress(wfWorkNodeItemNext);
            if (wfWorkNodeItemNext == null)
                throw new BussinessException("条件节点:下一个流程已经不存在流程节点，请联系系统管理员");
        }

        if (WfConstants.ApproveStates.REJECT.getValue().equals(wfDocApprove.getApproveState())) {
            CwWfWorkApprove cwWfWorkApprove = cwWfWorkApproveMapper.selectByPrimaryKey(wfDocApprove.getNextWorkId());
            cwWfWorkApprove.saveInit();
            cwWfWorkApprove.setCreateTime(new Date());
            cwWfWorkApprove.setId(BaseUtil.getUUID());
            cwWfWorkApprove.setReSubmit(null);
            cwWfWorkApprove.setApproveOpinion(null);
            cwWfWorkApprove.setApproveTime(null);
            cwWfWorkApprove.setApproveDetails(null);
            cwWfWorkApprove.setPreviousId(sourceId);
            cwWfWorkApprove.setWtState(WfConstants.wtStates.WAIT.getValue());
            //处理返回首节点的情况,回源节点不需要处理
            CwWfWorkNodeItem nodeItem = cwWfWorkNodeItemMapper.selectByPrimaryKey(wfDocApprove.getNextNodeId());
            if (WfConstants.ReSubmits.START.getValue().equals(wfDocApprove.getReSubmit())) {
                // if (!WfConstants.ApproveRoles.USER.getValue().equals(nodeItem.getApproveRole()) && StringUtil.isNoneEmpty(approve.getNextUser())) {
                if (StringUtil.isNoneEmpty(approve.getNextUser())) {
                    //若没有选在用户
                    cwWfWorkApprove.setCurrUser(approve.getNextUser());
                    //获取到额外的用户信息
                    UserInfo userInfo = SSOUtils.getUser(approve.getNextUser());
                    cwWfWorkApprove.setApproveUsername(userInfo.getRealName());
                    cwWfWorkApprove.setApproveUserId(userInfo.getId());
                }
                cwWfWorkApprove.setCurrNodeId(wfWorkNodeItemNext.getId());
            } else {
                //处理当前是会签节点
                if (StringUtil.isNoneEmpty(nodeItem.getNodeType()) && WfConstants.NodeTypes.GROUP.getValue().equals(nodeItem.getNodeType())) {
                    List<CwWfWorkApprove> cwWfWorkApproveList = getCwWfWorkApproves(cwWfWorkApprove, nodeItem, approve.getNodeParams());
                    if (cwWfWorkApproveMapper.batchInsert(cwWfWorkApproveList) < cwWfWorkApproveList.size())
                        throw new BussinessException("创建会签审批失败,请联系管理员");
                    //调整驳回状态未审批状态
                    if (cwWfDocApproveMapper.updateApproveState(WfConstants.ApproveStates.DOING.getValue(), workApprove.getDocId(), null, null, null, workApprove.getCurrUser(), new Date()) <= 0)
                        throw new BussinessException("更新文档失败");
                    workApprove.setApproveOpinion(WfConstants.ApproveOpinion.AGREE.getValue());
                    workApprove.setHandler(WfConstants.ApproveStates.DOING.getValue());
                    return Result.ok(workApprove);
                }
            }
            cwWfWorkApprove.setNodeParams(null);
            if (cwWfWorkApproveMapper.insert(cwWfWorkApprove) <= 0)
                throw new BussinessException("创建下个待办失败01");
            //调整驳回状态未审批状态
            if (cwWfDocApproveMapper.updateApproveState(WfConstants.ApproveStates.DOING.getValue(), workApprove.getDocId(), null, null, null, workApprove.getCurrUser(), new Date()) <= 0)
                throw new BussinessException("更新文档失败");
            workApprove.setApproveOpinion(WfConstants.ApproveOpinion.AGREE.getValue());
            workApprove.setHandler(WfConstants.ApproveStates.DOING.getValue());
            return Result.ok(workApprove);
        }
        //下一个节点是会签节点
        if (StringUtil.isNoneEmpty(wfWorkNodeItemNext.getNodeType()) && WfConstants.NodeTypes.GROUP.getValue().equals(wfWorkNodeItemNext.getNodeType())) {
            List<CwWfWorkApprove> cwWfWorkApproveList = getCwWfWorkApproves(workApprove, wfWorkNodeItemNext, approve.getNodeParams());
            if(cwWfWorkApproveList.size()==0)
                throw new BussinessException("指定的会签节点不存在用户，请联系管理员！");
            if (cwWfWorkApproveMapper.batchInsert(cwWfWorkApproveList) < cwWfWorkApproveList.size())
                throw new BussinessException("创建会签审批失败,请联系管理员");
            workApprove.setApproveOpinion(WfConstants.ApproveOpinion.AGREE.getValue());
            workApprove.setHandler(WfConstants.ApproveStates.DOING.getValue());
            return Result.ok(workApprove);
        }

        //创建下一个阶段的待办
        workApprove.saveInit();
        workApprove.setCreateTime(new Date());
        workApprove.setId(BaseUtil.getUUID());
        workApprove.setCurrNodeId(wfWorkNodeItemNext.getId());
        if (WfConstants.NodeTypes.NORMAL.getValue().equals(wfWorkNodeItemNext.getNodeType()) &&  WfConstants.ApproveRoles.USER.getValue().equals(wfWorkNodeItemNext.getApproveRole())) {
            workApprove.setCurrUser(wfWorkNodeItemNext.getApproveUser());
            workApprove.setApproveUsername(wfWorkNodeItemNext.getApproveUsername());
            workApprove.setApproveUserId(wfWorkNodeItemNext.getApproveUserId());
        } else if (WfConstants.NodeTypes.LEADER.getValue().equals(wfWorkNodeItemNext.getNodeType())) { //直属领导
            // 获取当前的直属领导信息
            if(StringUtil.isNoneEmpty(approve.getNextUserId())){
                Assert.notEmpty(approve.getNextUser(),"01:没找到当前用户的直接领导");
                Assert.notEmpty(approve.getNextUserName(),"01:没找到当前用户的直接领导");
                Assert.notEmpty(approve.getNextUserId(),"01:没找到当前用户的直接领导");
                workApprove.setCurrUser(approve.getNextUser());
                workApprove.setApproveUsername(approve.getNextUserName());
                workApprove.setApproveUserId(approve.getNextUserId());
            }else{
                //获取当前用户所在部门
                String user = approve.getCurrUser();
                UserInfo userInfo = SSOUtils.getUser(user);
                String userName = StringUtil.isNoneEmpty(userInfo.getLeader())?userInfo.getLeader():userInfo.getDeptLeader();
                String userId = StringUtil.isNoneEmpty(userInfo.getLeaderId())?userInfo.getLeader():userInfo.getDeptLeaderId();
                String realName = StringUtil.isNoneEmpty(userInfo.getLeaderName())?userInfo.getLeaderName():userInfo.getDeptLeaderName();
                Assert.notEmpty(userId,"没找到当前用户的直接领导");
                workApprove.setCurrUser(userName);
                workApprove.setApproveUsername(realName);
                workApprove.setApproveUserId(userId);
            }
        } else if (WfConstants.NodeTypes.DEPT_LEADER.getValue().equals(wfWorkNodeItemNext.getNodeType())) {
            if(!StringUtil.isNoneEmpty(wfWorkNodeItemNext.getDeptNo()))
                throw new BussinessException("01:审批流程没有找到具体的部门，或部门长");
            Department department = SSOUtils.getDepartment(wfWorkNodeItemNext.getDeptNo());
            if(department==null)
                throw new BussinessException("02:审批流程没有找到具体的部门，或部门长");
            String user =department.getLeader();
            Assert.notEmpty(user,"没找到当前部门的直接领导");
            UserInfo userInfo = SSOUtils.getUser(user);

            workApprove.setCurrUser(userInfo.getUserName());
            workApprove.setApproveUsername(userInfo.getRealName());
            workApprove.setApproveUserId(userInfo.getId());
        } else {
            Assert.notEmpty(approve.getNextUser(), "没有选择下一个审批用户");
            workApprove.setCurrUser(approve.getNextUser());
            UserInfo userInfo = SSOUtils.getUser(approve.getNextUser());
            workApprove.setApproveUsername(userInfo.getRealName());
            workApprove.setApproveUserId(userInfo.getId());
        }
        workApprove.setDocNo(wfDocApprove.getDocNo());
        workApprove.setDocName(wfDocApprove.getDocName());
        //edit by wanghao time 2024-05-20 20:21 解决流程在独立表单中的审批模式，不用把表单数据嵌入到字段脚本中
        //workApprove.setNodeParams(approve.getNodeParams());
        workApprove.setPreviousUser(workApprove.getCurrUser());
        workApprove.setApproveOpinion(null);
        workApprove.setApproveTime(null);
        workApprove.setPreviousId(sourceId);

        workApprove.setWtState(WfConstants.wtStates.WAIT.getValue());
        workApprove.setNodeParams(null);
        if (cwWfWorkApproveMapper.insert(workApprove) <= 0)
            throw new BussinessException("创建下个待办失败");
        workApprove.setApproveOpinion(WfConstants.ApproveOpinion.AGREE.getValue());
        workApprove.setHandler(WfConstants.ApproveStates.DOING.getValue());
        return Result.ok(workApprove);
    }


    private List<CwWfWorkApprove> getCwWfWorkApproves(CwWfWorkApprove source, CwWfWorkNodeItem cwWfWorkNodeItem, String params) {

        List<UserInfo> userInfos = countersignNodeUserInfoByCurrNode(cwWfWorkNodeItem);
        List<CwWfWorkApprove> cwWfWorkApproves = new ArrayList<>();
        String sourceId = source.getId();
        userInfos.forEach(c -> {
            CwWfWorkApprove workApprove = new CwWfWorkApprove();
            MyObjectUtils.cloneBean(source, workApprove);
            workApprove.saveInit();
            workApprove.setCreateTime(new Date());
            workApprove.setId(BaseUtil.getUUID());
            workApprove.setCurrNodeId(cwWfWorkNodeItem.getId());
            workApprove.setCurrUser(c.getUserName());
            workApprove.setApproveUsername(c.getRealName());
            workApprove.setApproveUserId(c.getId());
            workApprove.setDocNo(source.getDocNo());
            workApprove.setPreviousId(sourceId);
            workApprove.setDocName(source.getDocName());
            //edit by wanghao time 2024-05-20 20:21 解决流程在独立表单中的审批模式，不用把表单数据嵌入到字段脚本中
            //workApprove.setNodeParams(params);
            workApprove.setNodeParams(null);
            workApprove.setPreviousUser(source.getCurrUser());
            workApprove.setApproveOpinion(null);
            workApprove.setApproveTime(null);
            workApprove.setWtState(WfConstants.wtStates.WAIT.getValue());
            cwWfWorkApproves.add(workApprove);
        });
        return cwWfWorkApproves;
    }

    /**
     * 当前节点是会签节点
     *
     * @param cwWfWorkNodeItem
     */
    private List<CwWfWorkApprove> countersignNodeByCurrNode(CwWfDocApprove wfDocApprove, CwWfWorkApprove cwWfWorkApprove, CwWfWorkNodeItem cwWfWorkNodeItem) {
        //判断会签是否都完成
        //获取到所有用户的ID
        List uids = new ArrayList();
        if (WfConstants.ApproveRoles.USER.getValue().equals(cwWfWorkNodeItem.getApproveRole())) {
            uids = countersignIsUser(cwWfWorkNodeItem);
        }
        if (WfConstants.ApproveRoles.DEPT.getValue().equals(cwWfWorkNodeItem.getApproveRole())) {
            uids = countersignIsDept(cwWfWorkNodeItem);
        }
        if (WfConstants.ApproveRoles.UGROUP.getValue().equals(cwWfWorkNodeItem.getApproveRole())) {
            uids = countersignIsUserGrp(cwWfWorkNodeItem);
        }
        if(WfConstants.ApproveRoles.JOB.getValue().equals(cwWfWorkNodeItem.getApproveRole())
        ){
            uids = countersignIsDeptAndJob(cwWfWorkNodeItem);
        }
        //查询当前节点所有用户是否都已经审批完成
        //获取文档
        String docId = cwWfWorkApprove.getDocId();
        List<CwWfWorkApprove> cwWfWorkApproves = cwWfWorkApproveMapper.selectByDocIdAndNodeUser(uids, docId, cwWfWorkNodeItem.getId());
        if (cwWfWorkApproves.size() == 0)
            throw new BussinessException("会签审批待办级信息有误，不存记录");
        return cwWfWorkApproves;
    }

    private boolean isCompleteCountersign(CwWfDocApprove wfDocApprove, CwWfWorkApprove cwWfWorkApprove, CwWfWorkNodeItem cwWfWorkNodeItem) {
        List<CwWfWorkApprove> cwWfWorkApproves1 = countersignNodeByCurrNode(wfDocApprove, cwWfWorkApprove, cwWfWorkNodeItem).stream().filter(c -> c.getWtState().equals(WfConstants.wtStates.WAIT.getValue())).distinct().collect(Collectors.toList());
        return cwWfWorkApproves1.size() > 0;
    }

    private List<CwWfWorkApprove> getWaitCountersign(CwWfDocApprove wfDocApprove, CwWfWorkApprove cwWfWorkApprove, CwWfWorkNodeItem cwWfWorkNodeItem) {
        List<CwWfWorkApprove> cwWfWorkApproves1 = countersignNodeByCurrNode(wfDocApprove, cwWfWorkApprove, cwWfWorkNodeItem).stream().filter(c -> c.getWtState().equals(WfConstants.wtStates.WAIT.getValue())).distinct().collect(Collectors.toList());
        return cwWfWorkApproves1;
    }

    private List<String> countersignIsUser(CwWfWorkNodeItem cwWfWorkNodeItem) {
        String userId = cwWfWorkNodeItem.getApproveUserId();
        if (!StringUtil.isNoneEmpty(userId))
            throw new BussinessException("会签用户审批下：用户不能为空");
        return Arrays.asList(userId.split(","));
    }

    private List<String> countersignIsDept(CwWfWorkNodeItem cwWfWorkNodeItem) {
        String deptId = cwWfWorkNodeItem.getDeptNo();
        //通过部门回去到用户
        List<UserInfo> userInfos = SSOUtils.userInfoByDeptId(deptId);
        if (userInfos == null || userInfos.size() == 0)
            throw new BussinessException("当前部门下没有找到指定的用户集");
        return userInfos.stream().map(c -> c.getId()).collect(Collectors.toList());
    }

    private List<String> countersignIsDeptAndJob(CwWfWorkNodeItem cwWfWorkNodeItem) {
        String deptId = cwWfWorkNodeItem.getDeptNo();
        //通过部门回去到用户
        if(!StringUtil.isNoneEmpty(deptId)){
            UserInfo userInfo = SSOUtils.getUserInfo();
            if(userInfo==null)
                throw new BussinessException("用户没有登录");
            deptId = userInfo.getDeptId();
            // throw new BussinessException("会签节点没有指定岗位所在的组织，该岗位只能是某一部门下的全部指定岗位组，不可跨部门");
        }
        if(!StringUtil.isNoneEmpty(deptId))
            throw new BussinessException("会签节点没有指定岗位所在的组织，该岗位只能是某一部门下的全部指定岗位组，不可跨部门");
        Assert.notEmpty(cwWfWorkNodeItem.getJobId(),"岗位不存在");

        List<UserInfo> userInfos = SSOUtils.userInfoByUserJobAndDept(deptId,cwWfWorkNodeItem.getJobId());
        if (userInfos == null || userInfos.size() == 0)
            throw new BussinessException("当前部门下没有找到指定的用户集");
        return userInfos.stream().map(c -> c.getId()).collect(Collectors.toList());
    }

    private List<String> countersignIsUserGrp(CwWfWorkNodeItem cwWfWorkNodeItem) {
        String ugrp = cwWfWorkNodeItem.getDeptNo();
        //通过部门回去到用户
        List<UserInfo> userInfos = SSOUtils.getUserByUGrp(ugrp);
        if (userInfos == null || userInfos.size() == 0)
            throw new BussinessException("当前部门下没有找到指定的用户集");
        return userInfos.stream().map(c -> c.getId()).collect(Collectors.toList());
    }


    private List<UserInfo> countersignNodeUserInfoByCurrNode(CwWfWorkNodeItem cwWfWorkNodeItem) {
        //判断会签是否都完成
        //获取到所有用户的ID
        List<UserInfo> uids = new ArrayList();
        if (WfConstants.ApproveRoles.USER.getValue().equals(cwWfWorkNodeItem.getApproveRole())) {
            uids = countersignUserInfoIsUser(cwWfWorkNodeItem);
        }
        if (WfConstants.ApproveRoles.DEPT.getValue().equals(cwWfWorkNodeItem.getApproveRole())) {
            uids = countersignUserInfoIsDept(cwWfWorkNodeItem);
        }
        if (WfConstants.ApproveRoles.UGROUP.getValue().equals(cwWfWorkNodeItem.getApproveRole())) {
            uids = countersignUserInfoIsUserGrp(cwWfWorkNodeItem);
        }
        if (WfConstants.ApproveRoles.JOB.getValue().equals(cwWfWorkNodeItem.getApproveRole())) {
            uids = countersignUserInfoIsDeptAndJob(cwWfWorkNodeItem);
        }
        return uids;
    }

    private List<UserInfo> countersignUserInfoIsUser(CwWfWorkNodeItem cwWfWorkNodeItem) {
        String userId = cwWfWorkNodeItem.getApproveUserId();
        if (!StringUtil.isNoneEmpty(userId))
            throw new BussinessException("会签用户审批下：用户不能为空");
        List<String> uids = Arrays.asList(userId.split(","));
        List<String> ulogin = Arrays.asList(cwWfWorkNodeItem.getApproveUser().split(","));
        List<String> uname = Arrays.asList(cwWfWorkNodeItem.getApproveUsername().split(","));
        if (uids.size() != ulogin.size() && uids.size() != uname.size() && ulogin.size() != uname.size())
            throw new BussinessException("系统记录的会签审批用户数据正确");
        List<UserInfo> userInfos = new ArrayList<>();
        for (int i = 0; i < uids.size(); i++) {
            UserInfo userInfo = new UserInfo();
            userInfo.setId(uids.get(i));
            userInfo.setUserName(ulogin.get(i));
            userInfo.setRealName(uname.get(i));
            userInfos.add(userInfo);
        }
        return userInfos;
    }

    private List<UserInfo> countersignUserInfoIsDept(CwWfWorkNodeItem cwWfWorkNodeItem) {
        String deptId = cwWfWorkNodeItem.getDeptNo();
        //通过部门回去到用户
        List<UserInfo> userInfos = SSOUtils.userInfoByDeptId(deptId);
        if (userInfos == null || userInfos.size() == 0)
            throw new BussinessException("当前部门下没有找到指定的用户集");
        return userInfos;
    }

    private List<UserInfo> countersignUserInfoIsUserGrp(CwWfWorkNodeItem cwWfWorkNodeItem) {
        String ugrp = cwWfWorkNodeItem.getDeptNo();
        //通过部门回去到用户
        List<UserInfo> userInfos = SSOUtils.getUserByUGrp(ugrp);
        if (userInfos == null || userInfos.size() == 0)
            throw new BussinessException("当前部门下没有找到指定的用户集");
        return userInfos;
    }

    private List<UserInfo> countersignUserInfoIsDeptAndJob(CwWfWorkNodeItem cwWfWorkNodeItem) {
        String deptId = cwWfWorkNodeItem.getDeptNo();
        //通过部门回去到用户
        if(!StringUtil.isNoneEmpty(deptId)){
            UserInfo userInfo = SSOUtils.getUserInfo();
            if(userInfo==null)
                throw new BussinessException("用户没有登录");
            deptId = userInfo.getDeptId();
            // throw new BussinessException("会签节点没有指定岗位所在的组织，该岗位只能是某一部门下的全部指定岗位组，不可跨部门");
        }
        if(!StringUtil.isNoneEmpty(deptId))
            throw new BussinessException("会签节点没有指定岗位所在的组织，该岗位只能是某一部门下的全部指定岗位组，不可跨部门");
        Assert.notEmpty(cwWfWorkNodeItem.getJobId(),"岗位不存在");
        List<UserInfo> userInfos = SSOUtils.userInfoByUserJobAndDept(deptId,cwWfWorkNodeItem.getJobId());
        if (userInfos == null || userInfos.size() == 0)
            throw new BussinessException("当前部门下没有找到指定的用户集");
        return userInfos;
    }


    private CwWfWorkNodeItem resolveExpress(List<CwWfWorkNodeItem> items, Map<String, Object> data, Map<String, String> express,boolean isStr) {
        if (express == null && express.size() == 0) {
            return null;
        }
        try {
            if (data == null || data.size() == 0)
                return items.get(0);
            ExpressionParser parser = new SpelExpressionParser();
            //通过evaluationContext.setVariable可以在上下文中设定变量。
            EvaluationContext context = new StandardEvaluationContext();
            data.forEach((k, v) -> {
                context.setVariable(k, v);
            });
            //参考取数判断
            //String str = "#bpm[student][age]>22 && #bpm[student][age]>25";
            Iterator<Map.Entry<String, String>> iterator = express.entrySet().stream().iterator();
            String nodeNo = "";
            while (iterator.hasNext()) {
                Map.Entry<String, String> entry = iterator.next();
                String k = entry.getKey();
                if(isStr && k.contains("|")){
                    k = k.split("\\|")[1];
                }
                String v = entry.getValue();

                Expression expression = parser.parseExpression(v);
                Boolean isMatch = expression.getValue(context, Boolean.class);
                if (isMatch) {
                    nodeNo = k;
                    break;
                }
            }
            final String node = nodeNo;
            if (!StringUtil.isNoneEmpty(nodeNo))
                throw new BussinessException("流程表达式没有匹配的项目，请联系管理员是否有配置参数错误");
            List<CwWfWorkNodeItem> nodeLst = items.stream().filter(c -> node.equals(c.getNodeNo())).collect(Collectors.toList());
            if (nodeLst.size() == 0)
                throw new BussinessException("没有满足条件的流程节点");
            if (nodeLst.size() > 1)
                throw new BussinessException("存在多个满足条件的流程节点");
            //
            return nodeLst.get(0);
        } catch (Exception ex) {
            throw new BussinessException("计算表达式错误" + ex.getMessage());
        }
    }

    /**
     * 通过条件节点获取下一个节点
     *
     * @param node
     * @return
     */
    @Override
    public CwWfWorkNodeItem getNodeByExpress(CwWfWorkNodeItem node) {
        String pStr = node.getNodeParams();
        return getNodeByExpress(node,pStr);
    }

    @Override
    public CwWfWorkNodeItem getNodeByExpress(CwWfWorkNodeItem node, String params) {
        String express = node.getNodeExpress();
        String pStr = params;
        ObjectMapper mapper = new ObjectMapper();
        try {
            List<CwWfWorkNodeCondition> conds = cwWfWorkNodeConditionMapper.selectByNodeId(node.getId());
            if ((conds == null || conds.size() == 0) && (!StringUtil.isNoneEmpty(express)) || !StringUtil.isNoneEmpty(pStr)) {
                CwWfWorkNodeItem item = cwWfWorkNodeItemMapper.selectByPrimaryKey(node.getNextNodeId());
                if (item == null)
                    throw new BussinessException("条件节点：下一个流程已经不存在流程节点，请联系系统管理员");
                return item;
            }
            List<String> cNodes = conds.stream().map(c -> c.getNextNodeNo()).distinct().collect(Collectors.toList());
            List<CwWfWorkNodeItem> nextNodes = cwWfWorkNodeItemMapper.selectByWfIdAndNode(node.getWfId(), cNodes);
            if (nextNodes == null || nextNodes.size() == 0)
                throw new BussinessException("条件节点下没有可用的节点");
            if (nextNodes.size() == 1 && WfConstants.NodeTypes.COND.getValue().equals(nextNodes.get(0).getNodeType())) {
                nextNodes.get(0).setNodeParams(node.getNodeParams());
                return getNodeByExpress(nextNodes.get(0));
            } else if (nextNodes.size() == 1) {
                return nextNodes.get(0);
            }
            Map<String, Object> dataMap = mapper.readValue(pStr, Map.class);
            //获取条件节点
            List<CwWfWorkNodeCondition> conditions = cwWfWorkNodeConditionMapper.selectByNodeId(node.getId());
            Map<String, String> expressMap = null;
            CwWfWorkNodeItem cwWfWorkNodeItem = null;
            if (conditions.size() > 0) {
                expressMap = conditions.stream().collect(Collectors.toMap(c->c.getId()+"|"+c.getNextNodeNo(), CwWfWorkNodeCondition::getNodeOutput, (k1, k2) -> k2));
                cwWfWorkNodeItem = resolveExpress(nextNodes, dataMap, expressMap,true);

            } else {
                expressMap = mapper.readValue(express, Map.class);
                cwWfWorkNodeItem = resolveExpress(nextNodes, dataMap, expressMap,false);
            }
            if (WfConstants.NodeTypes.COND.getValue().equals(cwWfWorkNodeItem.getNodeType())) {
                cwWfWorkNodeItem.setNodeParams(node.getNodeParams());
                return getNodeByExpress(cwWfWorkNodeItem);
            }
            return cwWfWorkNodeItem;
        } catch (JsonProcessingException e) {
            throw new BussinessException("获取条件节点错误" + e.getMessage());
        }
    }

    @Override
    public Result approveDetails(String docId) {
        List<CwWfWorkApprove> cwWfWorkApproveList = cwWfWorkApproveMapper.selectByDocId(docId);
        cwWfWorkApproveList.forEach(c->{
            if(!StringUtil.isNoneEmpty(c.getApproveOpinion()))
                c.setApproveOpinion("待审批");
        });
        return Result.ok(cwWfWorkApproveList);
    }

    @Override
    public CwWfWorkApprove queryById(String id) {
        return cwWfWorkApproveMapper.selectByPrimaryKey(id);
    }

    @Override
    public int queryCountWaitByUser(String currUser, String wtState) {
        return cwWfWorkApproveMapper.queryCountWaitByUser(currUser, wtState);
    }
}
