package com.chr.project.square.fms.service.impl;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseServiceImpl;
import com.chr.cache.ICache;
import com.chr.cache.LocalCache;
import com.chr.common.Constant;
import com.chr.common.CurrentUserHolder;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.dto.ProcessDetailsDto;
import com.chr.project.square.fms.dto.RequestProcessDto;
import com.chr.project.square.fms.dto.RequestMultiProcessReturnDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.*;
import com.chr.project.square.fms.service.OrderNoGeneratorService;
import com.chr.project.square.fms.service.ProcessFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.text.MessageFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessFlowServiceImpl extends BaseServiceImpl<ProcessFlowMapper, ProcessFlow> implements ProcessFlowService {
    @Autowired
    private ProcessDetailsMapper processDetailsMapper;
    @Autowired
    private ProcessFlowMapper processFlowMapper;

    @Autowired
    private ProcessDetailsTmpMapper processDetailsTmpMapper;
    @Autowired
    private ProcessFlowTmpMapper processFlowTmpMapper;
    @Autowired
    private ProcessFlowDetailsTmpMapper processFlowDetailsTmpMapper;

    @Autowired
    private OrderNoGeneratorService orderNoGeneratorService;
    @Autowired
    private ProcessFlowViewMapper processFlowViewMapper;
    @Autowired
    private ProcessFlowDetailsMapper processFlowDetailsMapper;
    @Autowired
    private CellMainDataMapper cellMainDataMapper;
    @Override
    protected ProcessFlowMapper mapper() {
        return processFlowMapper;
    }
    @Override
    protected ProcessFlow defaultModel() {
        return new ProcessFlow();
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int saveFlow(ProcessFlow processFlow) {
        if(processFlow == null )
            throw  new BussinessException(ErrorCode.PARAMETER_NULL);
        if(processFlow.getFlowType()==null){
            throw  new BussinessException("请输入流程类型，是复测还是正常流程");
        }
        //判断是新增还是修改
        //1 新增
        String cellTye =processFlow.getCellType();
        Long cellId =processFlow.getCellId();
        if(!StringUtil.isNoneEmpty(processFlow.getId())){
            if(null==cellId)
                throw  new BussinessException(ErrorCode.PARAMETER_NULL);
            CellMainData cmd = cellMainDataMapper.selectByPrimaryKey(cellId);
            if(!StringUtils.hasText(processFlow.getId()) && cmd==null)
                throw  new BussinessException(MessageFormat.format("当前提交的流程中没有找到指定的电芯型号{0}，请先维护电芯型号",cellTye));
            // 判断当前电芯型号是否已经存在流程
            ProcessFlow   pf =  processFlowMapper.selectByCellTypeId(cmd.getId(),processFlow.getFlowType());
            if( pf!=null){
                throw  new BussinessException(MessageFormat.format("当前提交的电芯型号{0}已经存在启用的流程，不能再创建流程",cellTye));
            }
            return super.save(processFlow);
        }
        if(processFlow.getUseState()== Constant.UseStates.EFFECTIVE.getValue()){
            ProcessFlow pf =  processFlowMapper.selectByPrimaryKey(processFlow.getId());
            ProcessFlow pf1 =  processFlowMapper.selectByCellTypeId(pf.getCellId(),processFlow.getFlowType());
            if( pf.getUseState()== Constant.UseStates.INVALID.getValue() && pf1!=null){
                throw  new BussinessException(MessageFormat.format("当前提交的电芯型号{0}已经存在启用的流程，不能再启用流程",pf.getCellType()));
            }
        }
        //2修改
        return super.save(processFlow);
    }

    @Override
    public List<ProcessFlowView> selectByCellTypeId(Long cellTypeId) {
        return processFlowViewMapper.selectByCellTypeId(cellTypeId, Constant.RequestProcessStates.NORMAL.getValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public Result<Integer> paramChangeApply(String flowDtId,Integer changeType) {
        if(changeType==null)
            changeType= Constant.ProcessChangeTypes.PARAM.getValue();
        //1、获取工艺参数
        ProcessDetails processDetails = processDetailsMapper.selectByFlowDtId(flowDtId);
        if(processDetails==null)
            return Result.ok(false);
        //2、获取流程明细
        ProcessFlowDetails processFlowDetails = processFlowDetailsMapper.selectByPrimaryKey(processDetails.getFlowDtId());
        if(processFlowDetails==null)
            return Result.ok(false);
        //3、获取流程
        ProcessFlow processFlow = processFlowMapper.selectByPrimaryKey(processFlowDetails.getFlowId());
        if(processFlow==null)
            return Result.ok(false);
        //写入数据到变更表
        String processDetailsStr = JSON.toJSONString(processDetails);
        String processFlowDetailsStr = JSON.toJSONString(processFlowDetails);
        String processFlowStr = JSON.toJSONString(processFlow);
        ProcessDetailsTmp processDetailsTmp = JSON.parseObject(processDetailsStr,ProcessDetailsTmp.class);
        ProcessFlowDetailsTmp processFlowDetailsTmp = JSON.parseObject(processFlowDetailsStr,ProcessFlowDetailsTmp.class);
        ProcessFlowTmp processFlowTmp = JSON.parseObject(processFlowStr,ProcessFlowTmp.class);
        processFlowTmp.setStatus(Constant.ApprovalStatus.CHANGE.getValue());
        processFlowTmp.setChangeType(changeType);
        Result<String> rs =  orderNoGeneratorService.generatorNo(MyConstant.OrderNoKey.FLOW_VERSION_NO,null,null);
        if(!rs.isSuccess())
            throw  new BussinessException(MessageFormat.format("{0}版本号初始化错误",processFlow.getFlowCode()));
        processFlowTmp.setFlowVersion(rs.getData());
        processFlowTmp.setCreateUser(CurrentUserHolder.getCurrentUser().toString());
        int i =0;
        i = processDetailsTmpMapper.insert(processDetailsTmp);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        processFlowTmp.setLastModifyTime(new Date());
        String user = CurrentUserHolder.getCurrentUser()==null?"":CurrentUserHolder.getCurrentUser().toString();
        processFlowTmp.setLastModifyUser(user);
        i=processFlowTmpMapper.insert(processFlowTmp);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        i = processFlowDetailsTmpMapper.insert(processFlowDetailsTmp);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        i = processFlowMapper.updateProcessFlowChangeTypeById(processFlow.getId(),changeType);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public Result<Integer> flowChangeApply(String flowId, Integer changeType) {
        if(changeType==null)
            changeType= Constant.ProcessChangeTypes.FLOW.getValue();
        int i = 0;
        //1、获取流程
        ProcessFlow processFlow = processFlowMapper.selectByPrimaryKey(flowId);
        if(processFlow==null)
            return Result.ok(false);
        List<ProcessFlowDetails> processFlowDetailsList = processFlowDetailsMapper.queryFlowDtsByFlowId(flowId);
        if(processFlowDetailsList==null || processFlowDetailsList.size()==0)
            return Result.ok(false);
        List<String> ids = processFlowDetailsList.stream().map(c->c.getId()).collect(Collectors.toList());
        List<ProcessDetails> processDetailsList =   processDetailsMapper.queryProcessDtsByFlowDtsId(ids);
        if(processDetailsList==null || processDetailsList.size()==0)
            return Result.ok(false);
        String processFlowStr = JSON.toJSONString(processFlow);
        ProcessFlowTmp processFlowTmp = JSON.parseObject(processFlowStr,ProcessFlowTmp.class);
        processFlowTmp.setStatus(Constant.ApprovalStatus.CHANGE.getValue());
        processFlowTmp.setChangeType(changeType);
        processFlowTmp.setLastModifyTime(new Date());
        String user = CurrentUserHolder.getCurrentUser()==null?"":CurrentUserHolder.getCurrentUser().toString();
        processFlowTmp.setLastModifyUser(user);
        Result<String> rs =  orderNoGeneratorService.generatorNo(MyConstant.OrderNoKey.FLOW_VERSION_NO,null,null);
        if(!rs.isSuccess())
            throw  new BussinessException(MessageFormat.format("{0}版本号初始化错误",processFlow.getFlowCode()));
        processFlowTmp.setFlowVersion(rs.getData());
        processFlowTmp.setCreateUser(CurrentUserHolder.getCurrentUser().toString());
        i = processFlowTmpMapper.insert(processFlowTmp);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        i = processFlowDetailsTmpMapper.insertBatch(processFlowDetailsList);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        i =processDetailsTmpMapper.insertBatch(processDetailsList);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        i = processFlowMapper.updateProcessFlowChangeTypeById(processFlow.getId(),changeType);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return Result.ok(true);
    }

    @Override
    public Result<Integer> flowDeleteApply(String flowId, Integer changeType) {
        return null;
    }

    @Override
    public Result<String> findProcessContentByFlow(RequestProcessDto requestProcessDto) {
        if(!StringUtil.isNoneEmpty(requestProcessDto.getProcessCode())
                || null==requestProcessDto.getState())
            return Result.ok(false,"参数必须包含流程、工艺、状太，正常状态是0");
        if(!StringUtil.isNoneEmpty(requestProcessDto.getFlowCode()) && !StringUtil.isNoneEmpty(requestProcessDto.getCellType()))
             return Result.ok(false,"流程编码和电芯类型不能为空");
        String flowCode = requestProcessDto.getFlowCode();
        //优先判断是否通过流程编码获取
        if(!StringUtil.isNoneEmpty(flowCode)){
            ProcessFlow processFlow =  processFlowMapper.findProcessFlowCellType(requestProcessDto.getCellType(),requestProcessDto.getState());
            if(processFlow==null)
                return Result.ok(false,requestProcessDto.getCellType()+"当前工艺流程不存在");
            flowCode=processFlow.getFlowCode();
        }
        String content = processFlowMapper.findProcessContentByFlow(flowCode, requestProcessDto.getProcessCode());
        if(!StringUtil.isNoneEmpty(content))
            return Result.ok(false,MessageFormat.format("没有找到指定的参数;流程[{0}],工艺编码[{1}]",requestProcessDto.getFlowCode(),requestProcessDto.getProcessCode()));
        return Result.ok(content);
    }
    @Override
    public Result<List<ProcessDetailsDto>> findMultiProcessContent(RequestMultiProcessReturnDto requestMultiProcessReturnDto)
    {
        if(requestMultiProcessReturnDto.getProcessCodes().size() < 1)
            return Result.ok(false,"工序编码数量小于1");
        if( !StringUtil.isNoneEmpty(requestMultiProcessReturnDto.getCellType()))
            return Result.ok(false,"电芯类型不能为空");
        ProcessFlow processFlow =  processFlowMapper.findProcessFlowCellType(requestMultiProcessReturnDto.getCellType(),requestMultiProcessReturnDto.getState());
        if(processFlow==null)
            return Result.ok(false,requestMultiProcessReturnDto.getCellType()+"当前工艺流程不存在");
        String flowCode = processFlow.getFlowCode();
        List<ProcessDetailsDto> processDetailsDtos= processFlowMapper.findProcessContentByMultiProcessAndFlow(flowCode, requestMultiProcessReturnDto.getProcessCodes());
        if(processDetailsDtos==null|| processDetailsDtos.size()==0)
        {
            StringBuilder builder = new StringBuilder();
            requestMultiProcessReturnDto.getProcessCodes().forEach(item->builder.append(item));
            return Result.ok(false,MessageFormat.format("没有找到指定的参数;流程[{0}],工艺编码[{1}]",flowCode,builder));
        }
        return Result.ok(true,processDetailsDtos);

    }
    @Override
    public Result<ProcessFlow> findProcessFlowCellType(String cellType, Integer flowType) {
        ProcessFlow processFlow = processFlowMapper.findProcessFlowCellType(cellType,flowType);
        if(null==processFlow)
            return Result.ok(false);
        return Result.ok(processFlow);
    }

    @Override
    public Result<ProcessFlowView> getNextProcess(String cellTypeId, String curProcess) {

        //通过缓存获取
        ICache<Object,Object> cache = LocalCache.getInstance();
        List<ProcessFlowView>  processFlowView  = null;
        //先从本地缓存读取
        Object o =cache.get(cellTypeId);
        if(o!=null)
            processFlowView = (List<ProcessFlowView>) o;
        else {
            processFlowView = processFlowViewMapper.selectByCellType(cellTypeId, Constant.RequestProcessStates.NORMAL.getValue());
            if (processFlowView == null || processFlowView.size() == 0) {
                Long cellId = Long.parseLong(cellTypeId);
                processFlowView = processFlowViewMapper.selectByCellTypeId(cellId, Constant.RequestProcessStates.NORMAL.getValue());
            }
        }
        if(processFlowView==null|| processFlowView.size()==0)
            return Result.ok(false,"当前工艺流程不存在");
        //判断流程是否满足要求
        List<String> flowSorts =  processFlowView.stream().map(c->c.getProcessCode()).collect(Collectors.toList());
        int idx = flowSorts.indexOf(curProcess)+1;
        if(flowSorts.size()<idx+1)
            return Result.ok(false,"当前已经是工艺的最后节点");
         while (true){
             String nextProcessCode = flowSorts.get(idx);
             Optional<ProcessFlowView> optional = processFlowView.stream().filter(c->nextProcessCode.equals(c.getProcessCode())).findFirst();
             if(!optional.isPresent())
                 return Result.ok(false,"当前工艺下一步动作不存在");
             ProcessFlowView process =optional.get();
             if(process.getStatus()== Constant.ProcessSkip.SKIP.getValue())
             {
                 idx++;
                 continue;
             }
             return Result.ok(optional.get());
         }
    }

    @Override
    public Result<List<ProcessFlowView>> getProcessFlows(Long cellTypeId) {
        //通过缓存获取
        ICache<Object,Object> cache = LocalCache.getInstance();
        List<ProcessFlowView>  processFlowView  = null;
        //先从本地缓存读取
        Object o =cache.get(cellTypeId);
        if(o!=null)
            processFlowView = (List<ProcessFlowView>) o;
        else{
            //若本地缓存没有，直接从数据库查找
            processFlowView  = processFlowViewMapper.selectByCellTypeId(cellTypeId, Constant.RequestProcessStates.NORMAL.getValue());
        }
        if(processFlowView==null || processFlowView.size()==0){
            return Result.ok(false,"流程为空");
        }
        return Result.ok(true,processFlowView);
    }




    @Override
    public Result<List<ProcessFlowView>> getProcessFlows(String cellType) {
        //通过缓存获取
        ICache<Object,Object> cache = LocalCache.getInstance();
        List<ProcessFlowView>  processFlowView  = null;
        //先从本地缓存读取
        Object o =cache.get(cellType);
        if(o!=null)
            processFlowView = (List<ProcessFlowView>) o;
        else{
            //若本地缓存没有，直接从数据库查找
            if(processFlowView==null|| processFlowView.size()==0){
                processFlowView =  processFlowViewMapper.selectByCellType(cellType, Constant.RequestProcessStates.NORMAL.getValue());
            }
        }
        if(processFlowView==null || processFlowView.size()==0){
            return Result.ok(false,"流程为空");
        }
        return Result.ok(true,processFlowView);
    }

    @Override
    public Result<ProcessFlowView> getNextProcess(List<ProcessFlowView> processFlowView, String curProcess) {
        if(processFlowView==null|| processFlowView.size()==0)
            return Result.ok(false,"当前工艺流程不存在");
        //判断流程是否满足要求
        List<String> flowSorts =  processFlowView.stream().map(c->c.getProcessCode()).collect(Collectors.toList());
        int idx = flowSorts.indexOf(curProcess)+1;
        if(flowSorts.size()<idx+1)
            return Result.ok(false,"当前已经是工艺的最后节点");
          while (true){
            String nextProcessCode = flowSorts.get(idx);
            Optional<ProcessFlowView> optional = processFlowView.stream().filter(c->nextProcessCode.equals(c.getProcessCode())).findFirst();
            if(!optional.isPresent())
                return Result.ok(false,"当前工艺下一步动作不存在");
            ProcessFlowView process =optional.get();
            if(process.getStatus()== Constant.ProcessSkip.SKIP.getValue())
            {
                idx++;
                continue;
            }
            return Result.ok(optional.get());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int del(String Id) {
        Integer i = processFlowDetailsMapper.queryFlowDtsCountByProcessId(Id);
        if(i>0)
            throw new BussinessException(ErrorCode.PROCESS_FLOW_DTS_IS_NOT_NULL);
        return super.del(Id);
    }



}
