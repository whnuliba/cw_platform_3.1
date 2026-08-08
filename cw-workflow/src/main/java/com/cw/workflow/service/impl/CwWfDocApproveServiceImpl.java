package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.Assert;
import com.chr.common.CurrentUserHolder;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.sso.entity.UserInfo;
import com.chr.sso.utils.SSOUtils;
import com.cw.workflow.WfConstants;
import com.cw.workflow.mapper.CwWfDocApproveMapper;
import com.cw.workflow.mapper.CwWfWorkApproveMapper;
import com.cw.workflow.mapper.CwWfWorkNodeItemMapper;
import com.cw.workflow.model.CwWfDocApprove;
import com.cw.workflow.model.CwWfDocumentMode;
import com.cw.workflow.model.CwWfWorkApprove;
import com.cw.workflow.model.CwWfWorkNodeItem;
import com.cw.workflow.service.CwWfDocApproveService;
import com.cw.workflow.service.CwWfDocumentModeService;
import com.cw.workflow.service.CwWfWorkApproveService;
import com.cw.workflow.service.CwSeqNoGeneratorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: CwWfDocApproveServiceImpl
 * @Date: Create in 9:22 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwWfDocApproveServiceImpl extends BaseServiceImpl<CwWfDocApproveMapper, CwWfDocApprove> implements CwWfDocApproveService {
    private String DOC_NO_KEY = "DOC_APPROVE";
    private String DOC_NO_LOCK = "DOC_APPROVE_LOCK";
    @Autowired
    private CwWfDocApproveMapper cwWfDocApproveMapper;
    @Autowired
    private CwWfWorkApproveService cwWfWorkApproveService;
    @Autowired
    private CwWfWorkApproveMapper cwWfWorkApproveMapper;
    @Autowired
    private CwWfWorkNodeItemMapper cwWfWorkNodeItemMapper;

    @Autowired
    private CwWfDocumentModeService cwWfDocumentModeService;
    @Autowired
    private CwSeqNoGeneratorService mdmSeqNoGeneratorService;
    @Override
    protected CwWfDocApproveMapper mapper() {
        return cwWfDocApproveMapper;
    }

    @Override
    protected CwWfDocApprove defaultModel() {
        return new CwWfDocApprove();
    }

    @Override
    public CwWfDocApprove selectByDocNo(String docNo) {
        return cwWfDocApproveMapper.selectByDocNo(docNo);
    }

    @Override
    public Result createForm(CwWfDocApprove cwWfDocApprove) {
        Assert.notEmpty(cwWfDocApprove.getTempDocNo(),"流程模板编码不能为空");
        ObjectMapper mapper = new ObjectMapper();
        if(StringUtil.isNoneEmpty(cwWfDocApprove.getDocNo()))
        {
            CwWfDocApprove cw =  cwWfDocApproveMapper.selectByDocNo(cwWfDocApprove.getDocNo());
            if(!WfConstants.ApproveStates.CREATE.getValue().equals(cw.getApproveState()) && !WfConstants.ApproveStates.REJECT.getValue().equals(cw.getApproveState()))
                throw new BussinessException("当前流程已经发起审批，无法完成");
            try {
                //edit by wanghao time 2024-05-21 8:08 解决流程在独立表单中的审批模式，不用把表单数据嵌入到字段脚本中
                //Map<String,Object> map =  mapper.readValue(cwWfDocApprove.getDocScript(),Map.class);
                //if(!map.containsKey("id") || map.get("id")==null || !StringUtil.isNoneEmpty(map.get("id").toString()))
                //map.put("id",cw.getFormId());
                // cwWfDocApprove.setDocScript(mapper.writeValueAsString(map));
                if(cwWfDocApproveMapper.updateDocScript(cwWfDocApprove.getDocNo(),null,
                        WfConstants.ApproveStates.REJECT.getValue().equals(cw.getApproveState())?cw.getApproveState():cwWfDocApprove.getApproveState(),
                        cw.getCreateUser(),new Date())<=0)
                    throw new BussinessException("更新流程失败");
                cw.setDocScript(cwWfDocApprove.getDocScript());
            }catch (Exception ex)
            {
                throw new BussinessException("文档解析错误|"+ex.getMessage());
            }
            return Result.ok(cw);
        }
        //创建流程编码
        CwWfDocumentMode cwWfDocumentMode = cwWfDocumentModeService.selectByDocNo(cwWfDocApprove.getTempDocNo());
        if(cwWfDocumentMode==null)
            throw new BussinessException("不存在流程模板");
        //必须是统一个工厂 才可与发起审批
        if(StringUtil.isNoneEmpty(cwWfDocApprove.getFactoryNo())){
            if(!cwWfDocApprove.getFactoryNo().equals(cwWfDocumentMode.getFactoryNo()))
                throw new BussinessException("当前提交的流程文档模板不是所属提交者的的工厂，请联系管理员");
        }
        //edit by wanghao time 2024-05-20 20:21 解决流程在独立表单中的审批模式，不用把表单数据嵌入到字段脚本中
//        if(!StringUtil.isNoneEmpty(cwWfDocApprove.getDocScript()))
//            throw new BussinessException("表单内容不能为空");
        if(cwWfDocApprove!=null && !StringUtil.isNoneEmpty(cwWfDocApprove.getId())){
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
            String dateStr = dateFormat.format(new Date());
            Result<String> result = mdmSeqNoGeneratorService.generatorNo(DOC_NO_KEY,dateStr,6,DOC_NO_LOCK);
            if(!result.isSuccess())
                throw new RuntimeException("获取流程编码失败");
            cwWfDocApprove.setDocNo(result.getData());
        }
        cwWfDocApprove.saveInit();
        String id = BaseUtil.getUUID();
        if(!StringUtil.isNoneEmpty(cwWfDocApprove.getFormId()))
            throw new BussinessException("表单ID不能为空");
        cwWfDocApprove.setId(id);
        cwWfDocApprove.setDocId(cwWfDocumentMode.getId());
        //cwWfDocApprove.setFormId(id);
        cwWfDocApprove.setDocName(cwWfDocumentMode.getDocName());
        cwWfDocApprove.setTempDocUri(cwWfDocumentMode.getDocUri());
        cwWfDocApprove.setDocScript(null);
        //cwWfDocApprove.setApproveState(WfConstants.ApproveStates.CREATE.getValue());
        try {
            //edit by wanghao time 2024-05-20 20:21 解决流程在独立表单中的审批模式，不用把表单数据嵌入到字段脚本中
//            Map<String,Object> map =  mapper.readValue(cwWfDocApprove.getDocScript(),Map.class);
//          if(!map.containsKey("id") || map.get("id")==null || !StringUtil.isNoneEmpty(map.get("id").toString()))
//             map.put("id",id);
//            cwWfDocApprove.setDocScript(mapper.writeValueAsString(map));
            if(cwWfDocApproveMapper.insert(cwWfDocApprove)<=0)
                throw new BussinessException("创建流程失败");
        }catch (Exception ex)
        {
            throw new BussinessException("文档解析错误|"+ex.getMessage());
        }
        return Result.ok(cwWfDocApprove);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public Result submitFlow(CwWfDocApprove cwWfDocApprove) {
        CwWfDocApproveService cwWfDocApproveService = (CwWfDocApproveService) AopContext.currentProxy();
        cwWfDocApprove.setApproveState(WfConstants.ApproveStates.DOING.getValue());
        //edit by wanghao time 2024-05-20 20:21 解决流程在独立表单中的审批模式，不用把表单数据嵌入到字段脚本中
        String script = cwWfDocApprove.getDocScript();
        Result<CwWfDocApprove> result = cwWfDocApproveService.createForm(cwWfDocApprove);
        if(!result.isSuccess())
            throw new BussinessException("创建表单失败:"+result.getMessage());
        CwWfDocApprove docApprove = result.getData();

        //获取流程审批节点
        CwWfWorkNodeItem cwWfWorkNodeItem = cwWfWorkNodeItemMapper.selectStartNode(docApprove.getDocId(), WfConstants.StartNodes.Y.name());
        if(cwWfWorkNodeItem==null)
            throw new BussinessException("当前无可用流程审批节点");
        //创建自己的审批记录
        CwWfWorkApprove cwWfWorkApprove = new CwWfWorkApprove();
        cwWfWorkApprove.saveInit();
        cwWfWorkApprove.setId(BaseUtil.getUUID());
        cwWfWorkApprove.setApproveTime(new Date());
        cwWfWorkApprove.setApproveOpinion(WfConstants.ApproveOpinion.START.getValue());
        cwWfWorkApprove.setWtState(WfConstants.wtStates.WAIT.getValue());
        if(CurrentUserHolder.getCurrentUser()==null)
        {
            cwWfWorkApprove.setCurrUser(cwWfDocApprove.getCreateUser());
        }
        UserInfo userInfo = SSOUtils.getUserInfo();
        if(userInfo!=null){
            cwWfWorkApprove.setApproveUsername(userInfo.getRealName());
        }
        cwWfWorkApprove.setCurrUser(CurrentUserHolder.getCurrentUser().toString());
        cwWfWorkApprove.setCurrNodeId(cwWfWorkNodeItem.getId());
        cwWfWorkApprove.setStartNodeId(cwWfWorkNodeItem.getId());
        //cwWfWorkApprove.setNodeParams(docApprove.getDocScript());
        cwWfWorkApprove.setDocId(docApprove.getId());
        cwWfWorkApprove.setDocUri(docApprove.getTempDocUri());
        cwWfWorkApprove.setApproveRole(WfConstants.ApproveRoles.USER.getValue());
        cwWfWorkApprove.setNextUser(cwWfDocApprove.getNextUser());
        cwWfWorkApprove.setNextUserId(cwWfDocApprove.getNextUserId());
        cwWfWorkApprove.setNextUserName(cwWfDocApprove.getNextUserName());
        //edit by wanghao time 2024-05-20 20:21 解决流程在独立表单中的审批模式，不用把表单数据嵌入到字段脚本中
        //cwWfWorkApprove.setNodeParams(cwWfDocApprove.getDocScript());
        cwWfWorkApprove.setDocName(cwWfDocApprove.getDocName());
        cwWfWorkApprove.setDocNo(cwWfDocApprove.getDocNo());
        if(cwWfWorkApproveMapper.insert(cwWfWorkApprove)<=0)
            throw new BussinessException("创建个人初始审批待办失败");
        if(CurrentUserHolder.getCurrentUser()==null)
            throw new BussinessException("获取用户信息失败");
        //获取到开始审批的节点
        cwWfWorkApprove.setApproveOpinion(WfConstants.ApproveOpinion.AGREE.getValue());
        cwWfWorkApprove.setHandler(WfConstants.ApproveStates.DOING.getValue());
        cwWfWorkApprove.setNodeParams(script);
        cwWfWorkApprove.setNextNode(cwWfDocApprove.getNextNode());
        cwWfWorkApproveService.doApprove(cwWfWorkApprove);
        return result;
    }

    @Override
    public CwWfDocApprove queryById(String id) {
        return cwWfDocApproveMapper.selectByPrimaryKey(id);
    }

    @Override
    public int save(CwWfDocApprove cwWfDocApprove) {
        Assert.notEmpty(cwWfDocApprove.getTempDocNo(),"流程模板编码不能为空");
        //创建流程编码
        CwWfDocumentMode cwWfDocumentMode = cwWfDocumentModeService.selectByDocNo(cwWfDocApprove.getTempDocNo());
        if(cwWfDocumentMode==null)
            throw new BussinessException("不存在流程模板");
        if(cwWfDocApprove!=null && !StringUtil.isNoneEmpty(cwWfDocApprove.getId())){
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
            String dateStr = dateFormat.format(new Date());
            Result<String> result = mdmSeqNoGeneratorService.generatorNo(DOC_NO_KEY,dateStr,6,DOC_NO_LOCK);
            if(!result.isSuccess())
                throw new RuntimeException("获取流程编码失败");
            cwWfDocApprove.setDocNo(result.getData());
        }
        return super.save(cwWfDocApprove);
    }
}
