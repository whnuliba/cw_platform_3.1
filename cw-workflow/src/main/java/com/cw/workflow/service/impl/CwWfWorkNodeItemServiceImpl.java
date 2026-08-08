package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.CurrentUserHolder;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.cw.workflow.WfConstants;
import com.cw.workflow.dto.NodeItemDto;
import com.cw.workflow.mapper.CwWfDocApproveMapper;
import com.cw.workflow.mapper.CwWfWorkApproveMapper;
import com.cw.workflow.mapper.CwWfWorkNodeConditionMapper;
import com.cw.workflow.mapper.CwWfWorkNodeItemMapper;
import com.cw.workflow.model.*;
import com.cw.workflow.service.CwWfDocApproveService;
import com.cw.workflow.service.CwWfDocumentModeService;
import com.cw.workflow.service.CwWfWorkApproveService;
import com.cw.workflow.service.CwWfWorkNodeItemService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Author: wanghao
 * @Description: CwWfWorkNodeItemServiceImpl
 * @Date: Create in 9:28 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwWfWorkNodeItemServiceImpl extends BaseServiceImpl<CwWfWorkNodeItemMapper, CwWfWorkNodeItem> implements CwWfWorkNodeItemService {
    @Autowired
    private CwWfWorkNodeItemMapper cwWfWorkNodeItemMapper;

    @Autowired
    private CwWfWorkNodeConditionMapper cwWfWorkNodeConditionMapper;

    @Autowired
    private CwWfDocumentModeService cwWfDocumentModeService;
    @Autowired
    private CwWfDocApproveService cwWfDocApproveService;
    @Autowired
    private CwWfDocApproveMapper cwWfDocApproveMapper;

    @Autowired
    private CwWfWorkApproveService cwWfWorkApproveService;
    @Autowired
    private CwWfWorkApproveMapper cwWfWorkApproveMapper;
    @Autowired

    private RedissonClient redissonClient;
    @Override
    protected CwWfWorkNodeItemMapper mapper() {
        return cwWfWorkNodeItemMapper;
    }

    @Override
    protected CwWfWorkNodeItem defaultModel() {
        return new CwWfWorkNodeItem();
    }

    @Override
    public CwWfWorkNodeItem queryNextNode(String formNo, String modelNo, String startType,String params) {
        CwWfDocumentMode cwWfDocumentMode = cwWfDocumentModeService.selectByDocNo(modelNo);
        if(cwWfDocumentMode==null)
            throw new BussinessException("审批模板不存在");
        //是否是创建节点
        if(WfConstants.StartNodes.Y.name().equals(startType)){
            // CwWfDocApprove wfDocApprove = cwWfDocApproveMapper.selectByPrimaryKey(workApprove.getDocId());
            CwWfWorkNodeItem wfWorkNodeItemStart = cwWfWorkNodeItemMapper.selectStartNode(cwWfDocumentMode.getId(), WfConstants.StartNodes.Y.name());
            if(wfWorkNodeItemStart==null)
                throw new BussinessException("初始节点已经不存在了，请联系管理员");
            //获取下一个节点的信息
            CwWfWorkNodeItem  wfWorkNodeItem = cwWfWorkNodeItemMapper.selectByPrimaryKey(wfWorkNodeItemStart.getNextNodeId());
            //判断是否是条件节点
            //处理下一个节点是条件节点
            if(WfConstants.NodeTypes.COND.getValue().equals(wfWorkNodeItem.getNodeType()))
                wfWorkNodeItem = cwWfWorkApproveService.getNodeByExpress(wfWorkNodeItem,params);
            return wfWorkNodeItem;
        }
        CwWfDocApprove cwWfDocApprove = cwWfDocApproveService.selectByDocNo(formNo);
        if(cwWfDocApprove==null)
            throw new BussinessException("表单已经不存在");

        if(CurrentUserHolder.getCurrentUser()==null)
            throw new BussinessException("没有获取到当前用户，请确认是否没有登录");
        String user = CurrentUserHolder.getCurrentUser().toString();
        //获取本条待办的记录
        List<CwWfWorkApprove> approves = cwWfWorkApproveMapper.selectByUserAndDocIdAndWtState(user,cwWfDocApprove.getId(), WfConstants.wtStates.WAIT.getValue());
        if(approves.size()!=1)
            throw new BussinessException("同表单存在多条待办记录,或不存在待办，数据异常，请联系管理员");
        //是否是整理流转接节点
        CwWfWorkApprove workApprove = approves.get(0);
        //获取下一个节点的信息
        CwWfWorkNodeItem  wfWorkNodeItemCurr = cwWfWorkNodeItemMapper.selectByPrimaryKey(workApprove.getCurrNodeId());
        if(wfWorkNodeItemCurr==null)
            throw new BussinessException("当前节点不存在");
        CwWfWorkNodeItem  wfWorkNodeItem = cwWfWorkNodeItemMapper.selectByPrimaryKey(wfWorkNodeItemCurr.getNextNodeId());
        if(wfWorkNodeItem ==null )
            throw new BussinessException("下一个节点不存在");
        //处理下一个节点是条件节点
        if(WfConstants.NodeTypes.COND.getValue().equals(wfWorkNodeItem.getNodeType()))
            wfWorkNodeItem = cwWfWorkApproveService.getNodeByExpress(wfWorkNodeItem,params);
        return wfWorkNodeItem;
    }

    @Override
    @Transactional(rollbackFor = Exception.class,isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public Result createNodeItem(String modeId,List<CwWfWorkNodeItem> data,String graph,List<CwWfWorkNodeLinks> nodeLinks) {
        if(data==null || data.size()==0)
            throw new BussinessException("不存在节点下信息");
        RLock lock =redissonClient.getLock("SAAS:COMMON:WORKFLOW:CREATE_NODE");
        try {
            if(lock.tryLock(5,60, TimeUnit.SECONDS)) {
                try{
                    List<CwWfWorkNodeItem> nodeItems =  cwWfWorkNodeItemMapper.selectByWfId(modeId);

                    List<Integer> indexList = data.stream().map(c->c.getStatus()).distinct().collect(Collectors.toList());
                    if(indexList.size()!=data.size())
                        throw new BussinessException("存在相同索引节点，可能是程序有bug，或者是人工伪造数据");
                    //确定要删除的项目
                    //List<String> dbIdList = nodeItems.stream().map(c->c.getId()).collect(Collectors.toList());
                    //List<String> subIdList =  data.stream().filter(c-> StringUtil.isNoneEmpty(c.getId())).map(c->c.getId()).collect(Collectors.toList());
                    //List<String> delIdList = dbIdList.stream().filter(c->!subIdList.contains(c)).collect(Collectors.toList());
                    if(cwWfWorkNodeItemMapper.deleteByWfId(modeId)<nodeItems.size())
                        throw new BussinessException("清除失败");
                    cwWfWorkNodeConditionMapper.deleteByWfId(data.get(0).getWfId());
                    data.stream().filter(c-> !StringUtil.isNoneEmpty(c.getId())).forEach(c->{
                        c.saveInit();
                        c.setId(BaseUtil.getUUID());
                        c.setWfId(modeId);
                    });

                    List<CwWfWorkNodeItem> starts =   data.stream().filter(c->WfConstants.StartNodes.Y.name().equals(c.getStart())).collect(Collectors.toList());
                    if(starts==null && starts.size()==0)
                        throw new BussinessException("该流程没有开始节点，将无法解析保存，请联系管理员");
                    if(starts.size()>1)
                        throw new BussinessException("该流程存在多个开始节点，无法保存");
                    if(starts==null || starts.size()==0)
                        throw new BussinessException("流程没有开始节点");
                    CwWfWorkNodeItem start = starts.get(0);
                    data.stream().forEach(c->c.setStartNodeId(start.getId()));

                    // handlerNodeRd(start,start,data);
                    calcNodeRelation(start,data);
                    List<CwWfWorkNodeCondition> conditions = new ArrayList<>();
                    data.forEach(cond->{
                        if(cond.getConditions()!=null && cond.getConditions().size()>0){
                            conditions.addAll(cond.getConditions());
                        }
                    });
                    if(conditions.size()>0)
                        cwWfWorkNodeConditionMapper.batchInsert(conditions);
                    if(cwWfWorkNodeItemMapper.batchInsert(data)<data.size())
                        throw new BussinessException("创建节点失败");
                    if(StringUtil.isNoneEmpty(graph)){
                        cwWfDocumentModeService.updateGraphScript(modeId,graph);
                    }
                    //计算ID状态
                    nodeLinks.forEach(c->{
                        CwWfWorkNodeItem item = getNode(data,c.getNodeNo());
                        CwWfWorkNodeItem nextItem = getNode(data,c.getNextNodeNo());
                        c.saveInit();
                        c.setId(BaseUtil.getUUID());
                        c.setNodeId(item.getId());
                        c.setWfId(modeId);
                        c.setNextNodeId(nextItem.getId());
                    });

                    cwWfWorkNodeConditionMapper.deleteLinksByWfId(data.get(0).getWfId());
                    if(cwWfWorkNodeConditionMapper.batchInsertLinks(nodeLinks)<nodeLinks.size())
                        throw new BussinessException("创建连接失败");
                    //处理连接节点，任何节点都可以一对多
                    //Map<String,List<CwWfWorkNodeLinks>> linkMap = nodeLinks.stream().collect(Collectors.groupingBy(CwWfWorkNodeLinks::getNodeNo));

                }catch (Exception ex){
                    throw new BussinessException(ex.getMessage());
                }finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            throw new BussinessException(e.getMessage());
        }
        //处理前后节点
        return Result.ok(true);
    }

    @Override
    public List<CwWfWorkNodeItem> selectByWfId(String wfId) {
        List<CwWfWorkNodeCondition> conditions= cwWfWorkNodeConditionMapper.selectByWfId(wfId);
        List<CwWfWorkNodeItem> nodeItems = cwWfWorkNodeItemMapper.selectByWfId(wfId);
        if(conditions==null || conditions.size()==0)
            return nodeItems;
        Map<String,List<CwWfWorkNodeCondition>> listMap = conditions.stream().collect(Collectors.groupingBy(c->c.getNodeId()));
        nodeItems.forEach(c->{
            if(listMap.containsKey(c.getId()))
                c.setConditions(listMap.get(c.getId()));
        });
        return nodeItems;
    }

    @Override
    public CwWfWorkNodeItem getNodeItem(String id) {
        return cwWfWorkNodeItemMapper.selectByPrimaryKey(id);
    }

    @Override
    public NodeItemDto selectLinksByNodeId(String formNo, String modelNo, String startType, String params) {

        CwWfDocumentMode cwWfDocumentMode = cwWfDocumentModeService.selectByDocNo(modelNo);
        if(cwWfDocumentMode==null)
            throw new BussinessException("审批模板不存在");
        //是否是创建节点
        if(WfConstants.StartNodes.Y.name().equals(startType)){
            // CwWfDocApprove wfDocApprove = cwWfDocApproveMapper.selectByPrimaryKey(workApprove.getDocId());
            CwWfWorkNodeItem wfWorkNodeItemStart = cwWfWorkNodeItemMapper.selectStartNode(cwWfDocumentMode.getId(), WfConstants.StartNodes.Y.name());
            if(wfWorkNodeItemStart==null)
                throw new BussinessException("初始节点已经不存在了，请联系管理员");

            List<CwWfWorkNodeLinks> links = cwWfWorkNodeConditionMapper.selectLinksByNodeId(wfWorkNodeItemStart.getId());
            List<String> nodeIds = links.stream().map(c->c.getNextNodeId()).collect(Collectors.toList());
            List<CwWfWorkNodeItem> cwWfWorkNodeItems = cwWfWorkNodeItemMapper.selectByIds(nodeIds);
            return new NodeItemDto(cwWfWorkNodeItems,wfWorkNodeItemStart);
        }
        CwWfDocApprove cwWfDocApprove = cwWfDocApproveService.selectByDocNo(formNo);
        if(cwWfDocApprove==null)
            throw new BussinessException("表单已经不存在");

        if(CurrentUserHolder.getCurrentUser()==null)
            throw new BussinessException("没有获取到当前用户，请确认是否没有登录");
        String user = CurrentUserHolder.getCurrentUser().toString();
        //获取本条待办的记录
        List<CwWfWorkApprove> approves = cwWfWorkApproveMapper.selectByUserAndDocIdAndWtState(user,cwWfDocApprove.getId(), WfConstants.wtStates.WAIT.getValue());
        if(approves.size()!=1)
            throw new BussinessException("同表单存在多条待办记录,或不存在待办，数据异常，请联系管理员");
        //是否是整理流转接节点
        CwWfWorkApprove workApprove = approves.get(0);
        //获取下一个节点的信息
        CwWfWorkNodeItem  wfWorkNodeItemCurr = cwWfWorkNodeItemMapper.selectByPrimaryKey(workApprove.getCurrNodeId());
        if(wfWorkNodeItemCurr==null)
            throw new BussinessException("当前节点不存在");

        List<CwWfWorkNodeLinks> links = cwWfWorkNodeConditionMapper.selectLinksByNodeId(wfWorkNodeItemCurr.getId());
        List<String> nodeIds = links.stream().map(c->c.getNextNodeId()).collect(Collectors.toList());
        List<CwWfWorkNodeItem> cwWfWorkNodeItems = cwWfWorkNodeItemMapper.selectByIds(nodeIds);
        if(cwWfWorkNodeItems==null || cwWfWorkNodeItems.size()==0)
            throw new BussinessException("下一个节点组或节点不存在");
        return new NodeItemDto(cwWfWorkNodeItems,wfWorkNodeItemCurr);

    }

    @Override
    public CwWfWorkNodeItem selectNextNodesByCondition(CwWfWorkNodeItem cwWfWorkNodeItem,String params) {
        if(!WfConstants.NodeTypes.COND.getValue().equals(cwWfWorkNodeItem.getNodeType()))
            throw new BussinessException("该节点不是条件节点");
        CwWfWorkNodeItem  wfWorkNodeItem = cwWfWorkNodeItemMapper.selectByPrimaryKey(cwWfWorkNodeItem.getId());
        if(wfWorkNodeItem ==null )
            throw new BussinessException("下一个节点不存在");
        //处理下一个节点是条件节点
        if(WfConstants.NodeTypes.COND.getValue().equals(wfWorkNodeItem.getNodeType()))
            wfWorkNodeItem = cwWfWorkApproveService.getNodeByExpress(wfWorkNodeItem,params);
        if(wfWorkNodeItem==null)
            throw new BussinessException("条件件后面没有匹配的节点");
        return wfWorkNodeItem;
    }

    private CwWfWorkNodeItem getNextNode(List<CwWfWorkNodeItem> list,String nodeNo){
        List<CwWfWorkNodeItem> nodes =  list.stream().filter(c->StringUtil.isNoneEmpty(c.getNodeNo())
                && nodeNo.equals(c.getNodeNo())).collect(Collectors.toList());
        if(nodes.size()>0)
            return nodes.get(0);
        return null;
    }
    private void handlerNodeRd(CwWfWorkNodeItem startNode,CwWfWorkNodeItem currNode,List<CwWfWorkNodeItem> nodelist){
        if(!currNode.getId().equals(startNode.getId()))
            currNode.setStart(WfConstants.StartNodes.N.name());
        if(!"#".equals(currNode.getNextNodeNo())){
            CwWfWorkNodeItem nextitem = getNextNode(nodelist,currNode.getNextNodeNo());
            if(nextitem==null)
                throw new BussinessException("存在节点为空的数据");
            currNode.setNextNodeId(nextitem.getId());
            currNode.setStartNodeId(startNode.getStartNodeId());
            nextitem.setPreviousNodeId(currNode.getId());
            handlerNodeRd(startNode,nextitem,nodelist);
        }else{
            //最后一个节点返回首节点
            currNode.setNextNodeId(startNode.getId());
            currNode.setStartNodeId(startNode.getId());
        }

    }

    private List<CwWfWorkNodeItem> getNextNode(List<CwWfWorkNodeItem> list,CwWfWorkNodeItem nodeNo){
        if(!StringUtil.isNoneEmpty(nodeNo.getNextNodeNo()))
            return new ArrayList<>();
        List<CwWfWorkNodeItem>  nodes=  list.stream().filter(c->StringUtil.isNoneEmpty(c.getNodeNo())
                && nodeNo.getNextNodeNo().equals(c.getNodeNo())).collect(Collectors.toList());
        return nodes;
    }

    private CwWfWorkNodeItem getNode(List<CwWfWorkNodeItem> list,String nodeNo){
        if(!StringUtil.isNoneEmpty(nodeNo))  //udf2下一节点 udf1 前节点
            return null;
        List<CwWfWorkNodeItem>  nodes=  list.stream().filter(c->StringUtil.isNoneEmpty(c.getNodeNo())
                && nodeNo.equals(c.getNodeNo())).collect(Collectors.toList());
        if(nodes==null || nodes.size()==0)
            throw new BussinessException("条件表达式或条件阶段有不存在的节点元素");
        if(nodes.size()>1)
            throw new BussinessException("存在多个相同编码的节点");
        return nodes.get(0);
    }

    private void calcNodeRelation(CwWfWorkNodeItem startNode,List<CwWfWorkNodeItem> nodelist){
        nodelist.forEach(c->{if(!StringUtil.isNoneEmpty(c.getNodeNo())) throw new BussinessException("节点编码不能为空");});
        List<String> nodes =  nodelist.stream().map(c->c.getNodeNo()).distinct().collect(Collectors.toList());
        if(nodes.size()!=nodelist.size())
            throw new BussinessException("存在相同编码的节点");

        //常规节点通过下一个节点找到节点
        //条建节点通过前一节点找到下一个节点
        nodelist.forEach(c->{
            if(!c.getId().equals(startNode.getId()))
                c.setStart(WfConstants.StartNodes.N.name());
            //判断是否是条件节点
            if(WfConstants.NodeTypes.COND.getValue().equals(c.getNodeType())){

                //条件节点只需要解析数据即可
                List<CwWfWorkNodeCondition> conditions = c.getConditions();
                if(conditions==null || conditions.size()==0)
                    return;
                conditions.forEach(cond->{
                    cond.saveInit();
                    CwWfWorkNodeItem item =  getNode(nodelist,cond.getNextNodeNo());
                    if(item==null)
                        throw new BussinessException("条件节点未配置，或者存在不可用条件，或者条件指定的节点不存在");
                    cond.setNextNodeNo(item.getNodeNo());
                    cond.setWfId(item.getWfId());
                    cond.setId(BaseUtil.getUUID());
                    cond.setNodeId(c.getId());
                    cond.setNextNodeId(item.getId());
                });
                if(!StringUtil.isNoneEmpty(c.getNextNodeNo()) && (conditions==null || conditions.size()==0))
                    throw new BussinessException("条件节点：默认节点和条件节点不能同时为空");
                List<CwWfWorkNodeItem> items =null;
                if(StringUtil.isNoneEmpty(c.getNextNodeNo())){
                    items = getNextNode(nodelist,c);
                }
                if((conditions==null || conditions.size()==0) && (!StringUtil.isNoneEmpty(c.getNextNodeNo())||items==null || items.size()==0))
                    throw new BussinessException("条件节点：默认节点和条件节点不能同时为空");
                if(items==null || items.size()==0)
                    return;
                //随机默认下一个节点 ,
                //TODO 增加默认下一个节点的条件处
                c.setNextNodeId(items.get(0).getId());
                return;
            }
            List<CwWfWorkNodeItem> items = getNextNode(nodelist,c);
            if(items==null || items.size()==0) {
                //可能是最后一个节点
                c.setNextNodeId(startNode.getId());
                c.setStartNodeId(startNode.getId());
                return;
            }
            c.setNextNodeId(items.get(0).getId());
        });
    }


}
