package com.chr.fms.process.service.impl;

import com.chr.base.BaseSerialIdServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.Assert;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.fms.process.dto.ChangeProcessFlowSortDto;
import com.chr.fms.process.dto.ProcessDtsDto;
import com.chr.fms.process.entity.ProcessFlowDetails;
import com.chr.fms.process.entity.ProcessFlowDetailsTmp;
import com.chr.fms.process.entity.ProcessInfo;
import com.chr.fms.process.mapper.ProcessDetailsTmpMapper;
import com.chr.fms.process.mapper.ProcessFlowDetailsTmpMapper;
import com.chr.fms.process.pojo.SkipProcessPo;
import com.chr.fms.process.service.ProcessFlowDetailsTmpService;
import com.chr.fms.process.service.ProcessInfoService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessFlowDetailsTmpServiceImpl extends BaseSerialIdServiceImpl<ProcessFlowDetailsTmpMapper, ProcessFlowDetailsTmp> implements ProcessFlowDetailsTmpService {
    @Autowired
    private ProcessFlowDetailsTmpMapper processFlowDetailsTmpMapper;
    @Autowired
    private ProcessDetailsTmpMapper processDetailsTmpMapper;

    @Autowired
    private RedissonClient redissonClient;

    private static final String  startNodeHead = "##";

    @Autowired
    private ProcessInfoService processInfoService;
    @Override
    protected ProcessFlowDetailsTmpMapper mapper() {
        return processFlowDetailsTmpMapper;
    }
    @Override
    protected ProcessFlowDetailsTmp defaultModel() {
        return new ProcessFlowDetailsTmp();
    }
    @Override
    public List<ProcessDtsDto> queryProcessFlowDtsByProcessId(String processId) {
        return processFlowDetailsTmpMapper.queryProcessFlowDtsByProcessId(processId);
    }
    @Override
    public Integer queryFlowDtsMaxSortByProcessId(String processId) {
        Integer i = processFlowDetailsTmpMapper.queryFlowDtsMaxSortByProcessId(processId);
        if(i==null) i=0;
        return i ;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized int reloadFlowSort(List<ChangeProcessFlowSortDto> changeProcessFlowSortDtos) {
        int i = processFlowDetailsTmpMapper.updateBatch(changeProcessFlowSortDtos);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return i;
    }

    @Override
    public int updateSkipProcessByIdAndState(SkipProcessPo data) {
        return processFlowDetailsTmpMapper.updateSkipProcessByIdAndState(data.getId(),data.getStatus(),data.getState());
    }

    private void calcProcessIndex(List<ProcessFlowDetailsTmp> out,List<ProcessFlowDetailsTmp> flowDetailsTmps,ProcessFlowDetailsTmp start){
           if(out==null)
               throw new BussinessException("接收队列不能为空");
            if(flowDetailsTmps.size()==0)
                return;
            if(!StringUtil.isNoneEmpty(start.getNextProcessNode()))
                return;
            ProcessFlowDetailsTmp sNode =  null;
            boolean found = true;
          Iterator<ProcessFlowDetailsTmp> iterator = flowDetailsTmps.iterator();
           while (iterator.hasNext()){
               ProcessFlowDetailsTmp tmp = iterator.next();
                if(!StringUtil.isNoneEmpty(tmp.getProcessCode()))
                    throw new BussinessException("存在工序为空的节点");
                if(tmp.getProcessCode().trim().equals(start.getNextProcessNode().trim())){
                    out.add(tmp);
                    iterator.remove();
                    sNode = tmp;
                    found = false;
                    break;
                }
            }
            //没有找到下一个节点
            if(found)
            {
                throw new BussinessException("节点参数配置可能不正确，请联系管理员.....");
            }
        calcProcessIndex(out,flowDetailsTmps,sNode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRES_NEW,isolation = Isolation.READ_COMMITTED)
    public Result createOrUpdateDts(List<ProcessFlowDetailsTmp> flowDetails) {
        if(flowDetails==null && flowDetails.size()==0)
            throw new BussinessException("流程项目不能为空");
        ProcessFlowDetailsTmp processFlowDetailsTmp = flowDetails.get(0);
        ProcessFlowDetailsTmp startNode = null;
        int flowSize = flowDetails.size();
        List<String> prCodes = flowDetails.stream().map(c->c.getProcessCode()).distinct().collect(Collectors.toList());
        Map<String,List<ProcessFlowDetailsTmp>> grpMaps =  flowDetails.stream().collect(Collectors.groupingBy(c->c.getProcessCode()));
        List<String> codes = new ArrayList<>();
        if(prCodes.size()!=flowDetails.size()){
            grpMaps.forEach((k,v)->{
                if(v.size()>1){
                    codes.add(k);
                }
            });
            throw new BussinessException("存在相同的工序"+String.join(",",codes));
        }

        //先找到第一个工序
        Iterator<ProcessFlowDetailsTmp> iterator = flowDetails.iterator();
        while (iterator.hasNext()){
            ProcessFlowDetailsTmp tmp = iterator.next();
            if(StringUtil.isNoneEmpty(tmp.getPreProcessNode()) && startNodeHead.equals(tmp.getPreProcessNode().trim()))
            {
                startNode = tmp;
                iterator.remove();
                break;
            }
        }
        if(startNode==null)
            throw new BussinessException("没有找到开始节点，请确认开始节点是否初始数据");
        List<ProcessFlowDetailsTmp> flowDetailsTmps = new ArrayList<>();
        flowDetailsTmps.add(startNode);
        calcProcessIndex(flowDetailsTmps,flowDetails,startNode);
        if(flowSize!=flowDetailsTmps.size() || flowDetails.size()!=0){
            throw new BussinessException("工艺流程图分析失败,请联系管理员。。。。。");
        }
        //数据校验
        //1 工序不能重读
        //2 流程必须唯一
        List<ProcessInfo>  processInfos = processInfoService.queryAllProcess();
        Map<String,String> processMap = processInfos.stream().collect(Collectors.toMap(c->c.getProcessCode(),k->k.getId(),(k1,k2)->k2));
        List<String> flows = flowDetailsTmps.stream().map(c->c.getFlowId()).distinct().collect(Collectors.toList());
        if(flows.size()!=1 || !StringUtil.isNoneEmpty(flows.get(0)))
            throw new BussinessException("01:流程编码不唯一或者不存在");
        List<String> processIds =  flowDetailsTmps.stream().map(c->{
            Assert.notEmpty(c.getProcessCode(),"节点工序不能为空");
            if(!processMap.containsKey(c.getProcessCode())){
                throw new BussinessException("02节点节点不存在");
            }
            String pId = processMap.get(c.getProcessCode());
            c.setProcessId(pId);
            Assert.notEmpty(c.getFlowId(),"02:流程编码不唯一或者不存在");
           return pId;
        }).collect(Collectors.toList());
        if(processIds.size()!=flowDetailsTmps.size())
            throw new BussinessException("存在重复的工序节点");
        RLock lock =redissonClient.getLock("fms:process:flow:"+processFlowDetailsTmp.getFlowId());
        try {
            if(lock.tryLock(5,60, TimeUnit.SECONDS)) {
                try{
                    int i = 0;

                   List<ProcessFlowDetailsTmp> detailsTmps = processFlowDetailsTmpMapper.queryFlowDtsByFlowId(processFlowDetailsTmp.getFlowId());

                   // Integer orgFlowCount = processFlowDetailsTmpMapper.queryFlowDtsCountByProcessId(processFlowDetailsTmp.getFlowId());
                   if(detailsTmps.size()>0){
                        i = processFlowDetailsTmpMapper.deleteByFlowId(processFlowDetailsTmp.getFlowId());
                       //删除历史流程
                       if(i<detailsTmps.size())
                           throw new BussinessException(MessageFormat.format("更新前保存节点失败,实际已经存在{0},只删除{1}",detailsTmps.size(),i));
                   }
                    Map<String,ProcessFlowDetailsTmp> allProcessId = detailsTmps.stream().collect(Collectors.toMap(ProcessFlowDetailsTmp::getProcessId,c->c,(k1,k2)->k2));
                    List<String> allIds = detailsTmps.stream().map(c->c.getId()).collect(Collectors.toList());
                    //
                    List<String> existIds = new ArrayList<>();
                    List<String> invalidIds = new ArrayList<>();
                    int index = 1;
                    List<ProcessFlowDetails> details = new ArrayList<>();
                    for (ProcessFlowDetailsTmp c :flowDetailsTmps){
                        c.saveInit();
                        //处理ID
                        if(allProcessId.containsKey(processMap.get(c.getProcessCode())))
                        {
                            ProcessFlowDetailsTmp processFlowDetailsTmp1 = allProcessId.get(processMap.get(c.getProcessCode()));
                            existIds.add(processFlowDetailsTmp1.getId());
                            c.setId(processFlowDetailsTmp1.getId());
                        }else {
                            c.setId(BaseUtil.getId());
                        }
                        c.setFlowSort(index);
                        index++;
                        ProcessFlowDetails   processFlowDetails = c;
                        details.add(processFlowDetails);
                    }
                    for(String id : allIds){
                        if(!existIds.contains(id))
                            invalidIds.add(id);
                    }
                    if(invalidIds.size()>0){
                        //删除对应无效参数
                        processDetailsTmpMapper.deleteProcessDtsByFlowDtsId(invalidIds);
                    }
                    if(processFlowDetailsTmpMapper.insertBatch(details)<flowDetailsTmps.size())
                        throw new BussinessException("保存失败，保存的实际数量和需要保存的数量不匹配");
                }catch (Exception ex){
                    throw new BussinessException(ex.getMessage());
                }finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            throw new BussinessException(e.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int del(String Id) {
        Integer i =  processDetailsTmpMapper.selectCountByFlowDtId(Id);
        if(i>0){
             i =processDetailsTmpMapper.deleteByFlowDtId(Id);
             if(i<=0)
                 throw new BussinessException(ErrorCode.UPDATE_DATA_EXCEPTION);
        }
        //throw new BussinessException(ErrorCode.PROCESS_FLOW_DTS_IS_NOT_NULL);
        //同步删除工艺参数

        ProcessFlowDetailsTmp processFlowDetailsTmp = processFlowDetailsTmpMapper.selectByPrimaryKey(Id);
        if(processFlowDetailsTmp==null)
            throw new BussinessException(ErrorCode.PROCESS_FLOW_DTS_IS_NULL);
         i = processFlowDetailsTmpMapper.deleteByPrimaryKey(Id);
        if(i<=0)
            throw new BussinessException(ErrorCode.UPDATE_DATA_EXCEPTION);
        List<ProcessFlowDetailsTmp> flowList = processFlowDetailsTmpMapper.queryFlowDtsByFlowId(processFlowDetailsTmp.getFlowId());
        List<ChangeProcessFlowSortDto> list = new ArrayList<>();
        for(int j =0;j<flowList.size();j++){
            ChangeProcessFlowSortDto changeProcessFlowSortDto = new ChangeProcessFlowSortDto();
            changeProcessFlowSortDto.setFlowSort(j+1);
            changeProcessFlowSortDto.setId(flowList.get(j).getId());
            list.add(changeProcessFlowSortDto);
        }
        if(list.size()>0){
            i = processFlowDetailsTmpMapper.updateBatch(list);
            if(i<=0)
                throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        }
        return i;
    }

    @Override
    public int save(ProcessFlowDetailsTmp processFlowDetailsTmp) {
        String flowId =processFlowDetailsTmp.getFlowId();
         List<ProcessFlowDetailsTmp>  processFlowDetailsTmps = processFlowDetailsTmpMapper.queryFlowDtsByFlowId(flowId);
        List<String> processIds = null;
         if(processFlowDetailsTmps!=null && processFlowDetailsTmps.size()>0){
             processIds = processFlowDetailsTmps.stream().map(c->c.getProcessId()).collect(Collectors.toList());
             if(processIds!=null && processIds.contains(processFlowDetailsTmp.getProcessId()))
             {
                 throw new BussinessException("已经存在相同的工艺编ID是"+processFlowDetailsTmp.getProcessId());
             }
         }
        return super.save(processFlowDetailsTmp);
    }
}
