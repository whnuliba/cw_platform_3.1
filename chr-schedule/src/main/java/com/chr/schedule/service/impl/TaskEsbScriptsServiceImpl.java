package com.chr.schedule.service.impl;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.fastjson.JSON;
import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.cache.RedisClientService;
import com.chr.common.ParamsUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.exception.ESBException;
import com.chr.common.exception.ESBRuntimeException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.communication.http.HttpUtil;
import com.chr.influx.*;
import com.chr.jdbc.DbHandler;
import com.chr.jdbc.DbUtil;
import com.chr.jdbc.InitConnection;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.chr.schedule.common.TaskNativeCache;
import com.chr.schedule.entity.ScheduleJob;
import com.chr.schedule.entity.TaskEsbScripts;
import com.chr.schedule.esb.*;
import com.chr.schedule.esb.actuator.EsbActuatorFactory;
import com.chr.schedule.esb.utils.EsbMapperUtils;
import com.chr.schedule.mapper.ScheduleJobMapper;
import com.chr.schedule.mapper.TaskEsbScriptsMapper;
import com.chr.schedule.service.TaskEsbScriptsService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import org.apache.http.HttpResponse;
import org.apache.http.concurrent.FutureCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/**
 * @Class TaskEsbScriptsServiceImpl
 * @author: wanghao
 * @Date:2022/9/26 11:03
 * @Version 1.0
 */
@Service
public class TaskEsbScriptsServiceImpl extends BaseServiceImpl<TaskEsbScriptsMapper, TaskEsbScripts> implements TaskEsbScriptsService {
    @Autowired
    private TaskEsbScriptsMapper taskEsbScriptsMapper;
    @Autowired
    javax.sql.DataSource dataSource;
    @Autowired
    private RedisClientService redisClientService;
    @Autowired
    private ScheduleJobMapper scheduleJobMapper;
    @Autowired
    DynamicRoutingDataSource dynamicRoutingDataSource;

    private final static String CONTENT_LENGTH = "Content-Length";

    private final static String GLOBAL_PARAMS_INPUT_LIST = "_esb_param_list";
    private final static String GLOBAL_PARAMS_INPUT_STR = "_esb_param_str";
    private final static String GLOBAL_PARAMS_RESULT_STR = "_esb_request_str";
    private final static String GLOBAL_PARAMS_REQUEST = "_esb_request";


    private final static String GLOBAL_PARAMS_REQUEST_RESULT = "_esb_request_result";

    private final static String GLOBAL_PARAMS_OUTPUT_STR = "_esb_result_str";
    private final static String GLOBAL_SESSION_TICKET = "_esb_session_key";

    private final static String GLOBAL_TASK_PREFIX = "_esb_";

    private final static String TASK_ESB = "task:esb";

    @Override
    protected TaskEsbScriptsMapper mapper() {
        return taskEsbScriptsMapper;
    }

    @Override
    protected TaskEsbScripts defaultModel() {
        return new TaskEsbScripts();
    }


    @Override
    public TaskEsbScripts selectScriptByTaskId(String taskId) {
        return taskEsbScriptsMapper.selectScriptByTaskId(taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int save(TaskEsbScripts taskEsbScripts) {
        TaskEsbScripts task =  taskEsbScriptsMapper.selectScriptByTaskId(taskEsbScripts.getTaskId());
        //获取job
        ScheduleJob scheduleJob = scheduleJobMapper.selectByPrimaryKey(taskEsbScripts.getTaskId());
        if(scheduleJob==null)
            throw new BussinessException("task不存在");
        if(!StringUtil.isNoneEmpty(taskEsbScripts.getScriptText()))
            redisClientService.hashDel(TASK_ESB,scheduleJob.getBusinessCode());
        if(task!=null){
            taskEsbScripts.updateInit();
            mapper().updateByPrimaryKeySelectiveByTaskId(taskEsbScripts);
            if(StringUtil.isNoneEmpty(taskEsbScripts.getScriptText())){
                redisClientService.hashPut(TASK_ESB,scheduleJob.getBusinessCode(),taskEsbScripts.getScriptText());
                String serialKey = BaseUtil.getUUID();
                redisClientService.hashPut(TaskNativeCache.SERIAL_KEY_GROUP,scheduleJob.getBusinessCode(),serialKey);
            }
            return 1;
        }
        taskEsbScripts.setId(BaseUtil.getUUID());
        taskEsbScripts.saveInit();
        mapper().insert(taskEsbScripts);
        if(StringUtil.isNoneEmpty(taskEsbScripts.getScriptText())){
            redisClientService.hashPut(TASK_ESB,scheduleJob.getBusinessCode(),taskEsbScripts.getScriptText());
            String serialKey = BaseUtil.getUUID();
            redisClientService.hashPut(TaskNativeCache.SERIAL_KEY_GROUP,scheduleJob.getBusinessCode(),serialKey);
        }
        return 1;
    }

    @Override
    public int updateByPrimaryKeySelectiveByTaskId(TaskEsbScripts task) {
        ScheduleJob scheduleJob = scheduleJobMapper.selectByPrimaryKey(task.getTaskId());
        task.setCreateTime(null);
        task.setCreateUser(null);
        task.setId(null);
        task.updateInit();
        int i = taskEsbScriptsMapper.updateByPrimaryKeySelectiveByTaskId(task);
        if(i<=0)
            throw new BussinessException("更新失败");
        if(StringUtil.isNoneEmpty(task.getScriptText())){
            redisClientService.hashPut(TASK_ESB,scheduleJob.getBusinessCode(),task.getScriptText());
            String serialKey = BaseUtil.getUUID();
            redisClientService.hashPut(TaskNativeCache.SERIAL_KEY_GROUP,scheduleJob.getBusinessCode(),serialKey);
        }
        return i;
    }

    @Override
    public Result busExec(String businessCode,Object data, HttpServletRequest request, HttpServletResponse response) {
        //先查询缓存是否存在脚本
        RegisterModel registerModel = null;
        /**
        String scriptStr = "";
        Object text = redisClientService.hashGet(TASK_ESB,businessCode);
        scriptStr = text==null?"":text.toString();
        if(!StringUtil.isNoneEmpty(scriptStr)){
            TaskEsbScripts scripts = taskEsbScriptsMapper.selectByBussCode(businessCode);
            if(scripts==null || !StringUtil.isNoneEmpty(scripts.getScriptText()))
                return Result.ok(false,"没有找到注册的接口，或者接口已经被禁用"+businessCode,null);
            //反写一次缓存
            scriptStr = scripts.getScriptText();
            if(StringUtil.isNoneEmpty(scriptStr))
                redisClientService.hashPut(TASK_ESB,businessCode,scriptStr);
        }
        //获取到脚本
        //RegisterModel registerModel = JSON.parseObject(scripts.getScriptText(),RegisterModel.class);
        ObjectMapper objectMapper = new ObjectMapper();
        */
        try {
            //registerModel = objectMapper.readValue(scriptStr, RegisterModel.class);
            registerModel = TaskNativeCache.getRegisterModel(businessCode);
        } catch (Exception e) {
            return Result.ok(false,"脚本反序列化失败"+e.getMessage(),null);
        }
        if(registerModel.getReceive()==null)
            registerModel.setReceive(new EsbReceive());
        registerModel.getReceive().setData(data);
        try {
            setReceiveHeader(registerModel.getReceive(),request);
            return exec(registerModel,businessCode);
        } catch (Exception e) {
            LogUtils.getInstance(this.getClass()).error(e.getMessage());
            return Result.ok(false,"总线执行错误"+businessCode,null);
        }
    }

    @Override
    public Result busExec(String businessCode, Object data) {
        //先查询缓存是否存在脚本
        /**
        String scriptStr = "";
        Object text = redisClientService.hashGet(TASK_ESB,businessCode);
        scriptStr = text==null?"":text.toString();
        if(!StringUtil.isNoneEmpty(scriptStr)){
            TaskEsbScripts scripts = taskEsbScriptsMapper.selectByBussCode(businessCode);
            if(scripts==null || !StringUtil.isNoneEmpty(scripts.getScriptText()))
                return Result.ok(false,"没有找到注册的接口，或者接口已经被禁用"+businessCode,null);
            //反写一次缓存
            scriptStr = scripts.getScriptText();
            if(StringUtil.isNoneEmpty(scriptStr))
                redisClientService.hashPut(TASK_ESB,businessCode,scriptStr);
        }
        //获取到脚本
        //RegisterModel registerModel = JSON.parseObject(scripts.getScriptText(),RegisterModel.class);

        ObjectMapper objectMapper = new ObjectMapper();
        */
        RegisterModel registerModel = null;
        try {
            //registerModel = objectMapper.readValue(scriptStr, RegisterModel.class);
            registerModel = TaskNativeCache.getRegisterModel(businessCode);
        } catch (Exception e) {
            return Result.ok(false,"脚本反序列化失败"+e.getMessage(),null);
        }
        if(registerModel.getReceive()==null)
            registerModel.setReceive(new EsbReceive());
        registerModel.getReceive().setData(data);
        try {
            return exec(registerModel,businessCode);
        } catch (Exception e) {
            LogUtils.getInstance(this.getClass()).error(e.getMessage());
            return Result.ok(false,"总线执行错误"+businessCode,null);
        }
    }
    private void setReceiveHeader(EsbReceive receive, HttpServletRequest request){
        Enumeration<String> headerNames =   request.getHeaderNames();
        if (receive==null)
            return;
        if(receive.getHeaders()==null)
        {
            receive.setHeaders(new LinkedHashMap<>());
        }
        while (headerNames.hasMoreElements()){
          String hedName = headerNames.nextElement();
          if(StringUtil.isNoneEmpty(hedName) && CONTENT_LENGTH.toLowerCase().equals(hedName.toLowerCase().replace(" ","")))
              continue;
          String hedValue = request.getHeader(hedName);
          Map<String,String> hedMap = receive.getHeaders();
          hedMap.merge(hedName,hedValue,(k1,k2)->{
                return k1+";"+k2;
           });
        }
    }

    @Override
    public Result exec(RegisterModel registerModel,String businessCode){
        //判断是否有请求进来
        if(registerModel==null)
            return Result.ok(false,"脚本不存在",null);
        Result receiveResult = null;
        Result requestResult = null;
        EsbReceive receive = registerModel.getReceive();
        String responseStr ="";
        //获取请求过来的参数
        Object receiveData = receive.getData();
        Map<String,Object> data = new LinkedHashMap<>();
        data.put(GLOBAL_PARAMS_REQUEST,receiveData);
        data.put("_esb_business_code",businessCode);
        if(receive.getHeaders()!=null)
           data.put(GLOBAL_PARAMS_REQUEST_HEADER,receive.getHeaders());
        //处理发起请求的部分
        Object origin = data.get(GLOBAL_PARAMS_REQUEST);
        //定义全局参数
        if(registerModel.getProp()!=null){
            EsbMapperUtils.getMapValue(registerModel.getProp(),data,null);
            registerModel.getProp().forEach((k,v)->{
                data.put(k,v);
            });
        }
        receive.setData(data);
        try {
            if(receive!=null){
                if(origin!=null && origin instanceof List){
                    data.put(GLOBAL_SESSION_TICKET,BaseUtil.getUUID());
                    data.put(GLOBAL_PARAMS_INPUT_LIST,origin);
                    data.put(GLOBAL_PARAMS_INPUT_STR,JSON.toJSONString(origin));
                    if(receive.getTasks()!=null && receive.getTasks().size()>0){
                        int i = 0;
                        for (EsbTask task: receive.getTasks()){
                            if(!StringUtil.isNoneEmpty(task.getId()))
                                task.setId(i+"");
                            Result _result   = execTaskBiz(task,data);
                            if(task.isOutput())
                                receiveResult = _result;
                            if(receiveResult==null &&i==receive.getTasks().size())
                                receiveResult = _result;

                            // $map.put(GLOBAL_TASK_PREFIX+task.getId(),receiveResult.getData());
                            if(task.getHttp()!=null)
                                receiveResult =receiveResult.isSuccess()?receiveResult:execTaskEsbHttp(task,data);
                            if(task.getActuator()!=null)
                                EsbActuatorFactory.handler(task,data);
                            i++;
                        }
                    }
                }
                else if(data!=null && origin instanceof Map){
                    ((Map<String, Object>) data).put(GLOBAL_PARAMS_INPUT_STR,JSON.toJSONString(origin));
                    ((Map<String, Object>) data).put(GLOBAL_SESSION_TICKET,BaseUtil.getUUID());
                    int i = 0;
                    if(receive.getTasks()!=null && receive.getTasks().size()>0){
                        for (EsbTask task: receive.getTasks()){
                            if(!StringUtil.isNoneEmpty(task.getId()))
                                task.setId(i+"");
                            Result _result   = execTaskBiz(task,(Map<String,Object>)data);
                            if(task.isOutput())
                                receiveResult = _result;
                            if(receiveResult==null &&i==receive.getTasks().size())
                                receiveResult = _result;
                            // ((Map<String, Object>) data).put(GLOBAL_TASK_PREFIX+task.getId(),receiveResult==null?new LinkedHashMap<String,Object>():receiveResult.getData());
                            if(task.getHttp()!=null)
                                execTaskEsbHttp(task, (Map<String, Object>) data);
                            if(task.getActuator()!=null)
                                EsbActuatorFactory.handler(task, (Map<String, Object>) data);
                            i++;
                        }
                    }
                }
                execLog(receive.getLog(),data,null);
            }

            EsbRequest esbRequest = registerModel.getRequest();

            Result<String> results = null;
            ObjectMapper mapper  = new ObjectMapper();
            Object respEntity = null;
            if(esbRequest !=null){
                if(origin !=null && origin instanceof List){
                    List<Map<String,Object>> lstData = null;
                    if(data!=null)
                        lstData =(List<Map<String,Object>>)data;
                    requestResult  = execRequestBiz(esbRequest,lstData);
                }
                else if(origin !=null && origin instanceof Map){
                    Map<String,Object> mapData = null;
                    if(data!=null)
                        mapData = (Map<String, Object>) origin;
                    requestResult  = execRequestBiz(esbRequest,data,mapData);
                }
                else
                    requestResult = execRequestBiz(esbRequest);

                if(requestResult!=null)
                    responseStr = requestResult.getData()==null?"":requestResult.getData().toString();
                //响应部分
                try {
                    if(StringUtil.isNoneEmpty(responseStr)){
                        try {
                            respEntity = mapper.readValue(responseStr,Object.class);
                        }catch (Exception ex){
                            respEntity =responseStr;
                        }
                    }
                    else if(receiveResult.isSuccess()){
                        respEntity = (Map<String, Object>) receiveResult.getData();
                    }
                    ((Map<String, Object>) data).put(GLOBAL_PARAMS_RESULT_STR,responseStr);

                    ((Map<String, Object>) data).put(GLOBAL_PARAMS_REQUEST_RESULT,respEntity);
                    int i = 0;
                    if(esbRequest.getTasks()!=null && esbRequest.getTasks().size()>0){
                        for (EsbTask task: receive.getTasks()){
                            Result _result   = execTaskBiz(task,(Map<String,Object>)data);
                            if(_result.isSuccess()){
                                if(!StringUtil.isNoneEmpty(task.getId()))
                                    task.setId(i+"");
                            }else {
                                ((Map<String, Object>) data).put(GLOBAL_TASK_PREFIX+task.getId(),new LinkedHashMap<String, Object>());
                            }
                            if(task.getHttp()!=null)
                                execTaskEsbHttp(task, (Map<String, Object>) data);
                            if(task.getActuator()!=null)
                                EsbActuatorFactory.handler(task, (Map<String, Object>) data);
                            i++;
                        }
                    }
                }catch (ESBException e){
                    if(data instanceof Map){
                        ((Map<String, Object>) data).put("_esb_error_message",e.getEsbMessage()==null?"系统执行错误":e.getEsbMessage());
                    }
                    // return Result.ok(ResponseEntity.success(responseStr));
                }
                //response是request的组成部分
            }
            EsbResponse esbResponse = registerModel.getResponse();
            if(esbResponse!=null){
                Object respArgs = esbResponse.getResult();
                Map<String, Object> _data = null;
                int i = 0;
                if(esbResponse.getTasks()!=null && esbResponse.getTasks().size()>0){
                    for (EsbTask task: receive.getTasks()){
                        Result _result   = execTaskBiz(task,(Map<String,Object>)data);
                        if(_result.isSuccess()){
                            if(!StringUtil.isNoneEmpty(task.getId()))
                                task.setId(i+"");
                        }else {
                            ((Map<String, Object>) data).put(GLOBAL_TASK_PREFIX+task.getId(),new LinkedHashMap<String, Object>());
                        }
                        if(task.getHttp()!=null)
                            execTaskEsbHttp(task, (Map<String, Object>) data);
                        if(task.getActuator()!=null)
                            EsbActuatorFactory.handler(task, (Map<String, Object>) data);
                        i++;
                    }
                }
                if(respArgs ==null)
                    return Result.ok(respEntity);
                if(respArgs instanceof Map){
                    _data = parseResponse(esbResponse,(Map<String, Object>)respArgs, (Map<String, Object>) data,false);
                    ((Map<String, Object>) data).put(GLOBAL_PARAMS_OUTPUT_STR,_data);
                }

                return Result.ok(_data);
            }
            return responseStr!=null?Result.ok(responseStr):Result.ok(ResponseEntity.success(((Map<String,Object>)receiveResult.getData()).get("data")));

        }catch (ESBException e){
            if(data instanceof Map){
                ((Map<String, Object>) data).put("_esb_error_message",e.getEsbMessage()==null?"系统执行错误":e.getEsbMessage());
            }
        }catch (IOException e){
            if(data instanceof Map){
                ((Map<String, Object>) data).put("_esb_error_message",e.getMessage()==null?"系统执行错误":e.getMessage());
            }
        }catch (ESBRuntimeException e){
            if(data instanceof Map){
                ((Map<String, Object>) data).put("_esb_error_message",e.getErrorMsg()==null?"系统执行错误":e.getErrorMsg());
            }
        }
        catch (Exception e){
            if(data instanceof Map){
                ((Map<String, Object>) data).put("_esb_error_message",e.getMessage()==null?"系统执行错误":e.getMessage());
            }
        }

        EsbResponse esbResponse = registerModel.getResponse();
        if(esbResponse==null || esbResponse.getErrorResult()==null || !(esbResponse.getErrorResult() instanceof  Map)){
            if(((Map<String, Object>)data).containsKey("_esb_error_message")){
                return Result.ok(ResponseEntity.error(((Map<String, Object>)data).get("_esb_error_message")));
            }
            return Result.ok(ResponseEntity.error());
        }
        Object respArgs = esbResponse.getErrorResult();
        Object _data = parseResponse(esbResponse,(Map<String, Object>)respArgs, (Map<String, Object>) data,true);
        return Result.ok(_data);
    }
    @Override
    public Result exec(String businessCode) {
        if(businessCode==null)
        {
            LogUtils.getInstance(this.getClass()).error("业务编码不存在");
            return Result.ok(false,"业务编码不存在",null);
        }
        Result result = null;

        /**
        String scriptStr = "";
        Object text = redisClientService.hashGet(TASK_ESB,businessCode);
        scriptStr = text==null?"":text.toString();
        if(!StringUtil.isNoneEmpty(scriptStr)){
            TaskEsbScripts scripts = taskEsbScriptsMapper.selectByBussCode(businessCode.toString());
            if(scripts==null || !StringUtil.isNoneEmpty(scripts.getScriptText()))
            {
                LogUtils.getInstance(this.getClass()).error("没有找到注册的接口，或者接口已经被禁用"+businessCode);
                return Result.ok(false,"没有找到注册的接口，或者接口已经被禁用"+businessCode,null);
            }
            //反写一次缓存
            scriptStr = scripts.getScriptText();
            if(StringUtil.isNoneEmpty(scriptStr))
                redisClientService.hashPut(TASK_ESB,businessCode,scriptStr);
        }

        ObjectMapper objectMapper = new ObjectMapper();
        */
        RegisterModel registerModel = null;
        try {
            registerModel = TaskNativeCache.getRegisterModel(businessCode);
            //registerModel = objectMapper.readValue(scriptStr, RegisterModel.class);
        } catch (Exception e) {
            LogUtils.getInstance(this.getClass()).error("脚本反序列化失败"+e.getMessage());
            return Result.ok(false,"脚本反序列化失败"+e.getMessage(),null);
        }
        if(registerModel.getReceive()==null)
            registerModel.setReceive(new EsbReceive());
        try {
            result =exec(registerModel,businessCode);
            if(!result.isSuccess())
            {
                LogUtils.getInstance(this.getClass()).error(result.getMessage());
            }
            return Result.ok(false,result.getMessage(),null);

        } catch (Exception e) {
            LogUtils.getInstance(this.getClass()).error(e.getMessage());
        }
        return result==null?Result.ok(false):result;
    }

    @Override
    public TaskEsbScripts selectByBussCode(String businessCode) {
        return taskEsbScriptsMapper.selectByBussCode(businessCode);
    }

    private Map<String, Object> parseResponse(EsbResponse response,Map<String,Object> respData, Map<String,Object> jsonObject,boolean error)  {
        Map<String,Object> map = new LinkedHashMap<>();
        if(!error && response.isEl() && response.getExpr()!=null){
            //此处采用EL表达式获取值
            EsbMapperUtils.argsExpression(respData,response.getExpr().getVariables(),jsonObject);
            return respData;
        }
        respData.forEach((k,v)->{
            if(v!=null && ParamsUtils.isRefArg(v.toString(),null))
            {
                String keyStr = ParamsUtils.getArgStr(v.toString(),null);
                map.put(k,EsbMapperUtils.getValue(jsonObject,keyStr,"",false));
            }else {
                map.put(k,v);
            }

        });
        return map;
    }
    private Result<String> execRequestBiz(EsbRequest esbRequest, Map<String,Object> map,Map<String,Object> origin) throws ESBException {
        //发起请求
        Object args = esbRequest.getArgs();
        if(args ==null)
            args = new LinkedHashMap<>();
        //获取参数
        String argsStr = JSON.toJSONString(args);
        try {
            if(!esbRequest.isOriginal_args()){
                if(args instanceof Map)
                {
                    Map<String,Object> _map = new LinkedHashMap<>();
                    Map<String,Object> rDataHed =(Map<String,Object>)args;
                    rDataHed.forEach((k,v)->{
                        if(map!=null && !ParamsUtils.isRefArg(v==null?"":v.toString(),null) && map.containsKey(k)) {
                            _map.put(k,map.get(k));
                        }else {
                            _map.put(k,v);
                        }
                    });
                    argsStr = JSON.toJSONString(_map);
                    argsStr =ParamsUtils.parseArgsProperties(argsStr,map,(m,s)->{
                        return EsbMapperUtils.getValue(m,s,"\"",true);
                    });
                }
            }
            else
            {
                argsStr =  JSON.toJSONString(origin);
            }

            String method = esbRequest.getMethod()==null?"POST":esbRequest.getMethod().toUpperCase();
            String resultStr = "";
            boolean async = esbRequest.isAsync();
            if(!async){
                if("POST".equals(method))
                    resultStr = HttpUtil.doPost(esbRequest.getRemoteUrl(),argsStr,esbRequest.getHeaders(),esbRequest.getTimeout());
                else if("GET".equals(method))
                    resultStr = HttpUtil.doGet(esbRequest.getRemoteUrl(),argsStr,esbRequest.getHeaders(),esbRequest.getTimeout());
                else
                    throw new ESBException("系统暂时不支持方法"+method);
            }
            if(async){
                if("POST".equals(method))
                    HttpUtil.doPostAsync(esbRequest.getRemoteUrl(),argsStr,esbRequest.getHeaders(),esbRequest.getTimeout(),null);
                else if("GET".equals(method))
                    HttpUtil.doGetAsync(esbRequest.getRemoteUrl(),argsStr,esbRequest.getHeaders(),esbRequest.getTimeout(),null);
                else
                    throw new ESBException("系统暂时不支持方法"+method);
            }

            return Result.ok(true,null,resultStr);
        } catch (Exception exception) {
            LogUtils.getInstance(this.getClass()).error(exception.getMessage());
            throw new ESBException(exception.getMessage());
        }
    }

    private Result execTaskEsbHttp(EsbTask task,Map<String,Object> map){
        //发起请求
        EsbHttp http = task.getHttp();
        if(http==null)
            return Result.ok(true);
        Object args = http.getArgs();
        if(args ==null)
            args = new LinkedHashMap<>();
        //获取参数
        String argsStr = JSON.toJSONString(args);
        try {
            if(!http.isArray() && args instanceof Map)
            {
                Map<String,Object> _map = new LinkedHashMap<>();
                Map<String,Object> rDataHed =(Map<String,Object>)args;
                rDataHed.forEach((k,v)->{
                    if(map!=null && !ParamsUtils.isRefArg(v==null?"":v.toString(),null) && map.containsKey(k)) {
                        _map.put(k,map.get(k));
                    }else {
                        _map.put(k,v);
                    }
                });
                argsStr = JSON.toJSONString(_map);
                argsStr =ParamsUtils.parseArgsProperties(argsStr,map,(m,s)->{
                    return EsbMapperUtils.getValue(m,s,"\"",true);
                });
            }
            else if(http.isArray()){
                String arrKey = http.getArrayKey();
                if(!StringUtil.isNoneEmpty(http.getArrayKey()))
                    throw new ESBException("http的入参类型是数组，但没有配置需要引用的key");
                String keyStr = ParamsUtils.getArgStr(arrKey.toString(),null);
                Object _args = EsbMapperUtils.getValue(map,keyStr,"",false);
                argsStr = JSON.toJSONString(_args);
            }
            String method = http.getMethod()==null?"POST":http.getMethod().toUpperCase();
            String resultStr = "";
            boolean async = http.isAsync();

            if(map.containsKey(GLOBAL_PARAMS_REQUEST_HEADER)){
                Object hedObj = map.get(GLOBAL_PARAMS_REQUEST_HEADER);
                final EsbHttp _http = http;
                if(hedObj!=null && hedObj instanceof Map){
                    if(_http.getHeaders()==null) _http.setHeaders(new LinkedHashMap<>());
                    Map<String,String> hedMap  = (Map<String, String>) hedObj;
                    hedMap.forEach((k,v)->{
                        _http.getHeaders().merge(k,v,(k1,k2)->k1);
                    });
                }
            }

            if(!async){
                if("POST".equals(method))
                    resultStr = HttpUtil.doPost(http.getRemoteUrl(),argsStr,http.getHeaders(),http.getTimeout());
                else if("GET".equals(method))
                    resultStr = HttpUtil.doGet(http.getRemoteUrl(),argsStr,http.getHeaders(),http.getTimeout());
                else
                    return Result.ok(false);
            }else{
                if("POST".equals(method))
                    HttpUtil.doPostAsync(http.getRemoteUrl(), argsStr, http.getHeaders(), http.getTimeout(), null);
                else if("GET".equals(method))
                    HttpUtil.doGetAsync(http.getRemoteUrl(),argsStr,http.getHeaders(),http.getTimeout(),null);
                else
                    return Result.ok(false);
            }

            //写入到上下文
            Map<String,Object> _map = (Map<String, Object>) map.get(GLOBAL_TASK_PREFIX+task.getId());
            if(_map==null){
                _map = new LinkedHashMap<>();
                map.put(GLOBAL_TASK_PREFIX+task.getId(),_map);
            }
            if(_map!=null)
            {
                //响应部分
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    if(StringUtil.isNoneEmpty(resultStr)){
                        if(!StringUtil.isNoneEmpty(http.getId()))
                            http.setId(task.getId());
                        try {
                            _map.put(GLOBAL_TASK_PREFIX+http.getId(),mapper.readValue(resultStr,Object.class));
                        }catch (Exception ex){
                            _map.put(GLOBAL_TASK_PREFIX+http.getId(),resultStr);
                        }
                    }
                }catch (Exception ex){
                    throw new ESBException("反序列化错误"+ex.getMessage());
                }
            }

            return Result.ok(true,null,resultStr);

        }catch (ESBRuntimeException e){
            LogUtils.getInstance(this.getClass()).error(e.getMessage());
            throw e;
        }
        catch (Exception exception) {
            LogUtils.getInstance(this.getClass()).error(exception.getMessage());
            throw new ESBRuntimeException(exception.getMessage());
        }
    }
    private Result<String> execRequestBiz(EsbRequest esbRequest) throws ESBException {
        try {
            //发起请求
            String method = esbRequest.getMethod()==null?"POST":esbRequest.getMethod().toUpperCase();
            Object requestArgObj = esbRequest.getArgs();
            String requestStr =null;
            if(requestArgObj!=null && !(requestArgObj instanceof String))
                requestStr = JSON.toJSONString(requestArgObj);
            else if(requestArgObj!=null && (requestArgObj instanceof String))
                requestStr =requestArgObj.toString();
            String resultStr = "";

            boolean async = esbRequest.isAsync();
            if(!async){
                if("POST".equals(method))
                    resultStr = HttpUtil.doPost(esbRequest.getRemoteUrl(),requestStr,esbRequest.getHeaders(),esbRequest.getTimeout());
                else if("GET".equals(method))
                    resultStr = HttpUtil.doGet(esbRequest.getRemoteUrl(),requestStr,esbRequest.getHeaders(),esbRequest.getTimeout());
                else
                    throw new ESBException("系统暂时不支持方法"+method);
            }
            if(async){
                if("POST".equals(method))
                    HttpUtil.doPostAsync(esbRequest.getRemoteUrl(),requestStr,esbRequest.getHeaders(),esbRequest.getTimeout(),null);
                else if("GET".equals(method))
                    HttpUtil.doGetAsync(esbRequest.getRemoteUrl(),requestStr,esbRequest.getHeaders(),esbRequest.getTimeout(),null);
                else
                    throw new ESBException("系统暂时不支持方法"+method);
            }


            return Result.ok(true,null,resultStr);

        } catch (Exception exception) {
            LogUtils.getInstance(this.getClass()).error(exception.getMessage());
            throw new ESBException(exception.getMessage());
        }
    }
    private Result<String> execRequestBiz(EsbRequest esbRequest, List<Map<String,Object>> list) throws ESBException {
        //发起请求
        Object args = esbRequest.getArgs();
        if(args ==null)
            args = new LinkedHashMap<>();
        //获取参数
        String argsStr = "";
        try {
            if(!esbRequest.isOriginal_args()){
                List<Map<String,Object>> mapList = new ArrayList<Map<String,Object>>();
                /**
                 * 若参数是列表时，arg需要配置一个列表模板[{}]
                 */
                if(args instanceof List)
                {
                    Map<String,String> rDataHed =(Map<String,String>)((List<?>) args).get(0);
                    list.forEach(c->{
                        Map<String,Object> map = new LinkedHashMap<>();
                        rDataHed.forEach((k,v)->{
                            if(c.containsKey(k)) {
                                map.put(k,v);
                            }
                        });
                        mapList.add(map);
                    });
                }
                argsStr = JSON.toJSONString(mapList);
            }
            else
            {
                argsStr =  JSON.toJSONString(list);
            }
            String method = esbRequest.getMethod()==null?"POST":esbRequest.getMethod().toUpperCase();
            String resultStr = "";
            boolean async = esbRequest.isAsync();
            if(!async){
                if("POST".equals(method))
                    resultStr = HttpUtil.doPost(esbRequest.getRemoteUrl(),argsStr,esbRequest.getHeaders(),esbRequest.getTimeout());
                else if("GET".equals(method))
                    resultStr = HttpUtil.doGet(esbRequest.getRemoteUrl(),argsStr,esbRequest.getHeaders(),esbRequest.getTimeout());
                else
                    throw new ESBException("当前只支持POST和GET方法");
            }
            if(async){
                if("POST".equals(method))
                    HttpUtil.doPostAsync(esbRequest.getRemoteUrl(),argsStr,esbRequest.getHeaders(),esbRequest.getTimeout(),null);
                else if("GET".equals(method))
                    HttpUtil.doGetAsync(esbRequest.getRemoteUrl(),argsStr,esbRequest.getHeaders(),esbRequest.getTimeout(),null);
                else
                    throw new ESBException("当前只支持POST和GET方法");
            }
            return Result.ok(true,null,resultStr);

        } catch (Exception exception) {
            LogUtils.getInstance(this.getClass()).error(exception.getMessage());
            throw new ESBException(exception.getMessage());
        }
    }

    private Result execTaskBiz(EsbTask task, List<Map<String,Object>> list, Map<String,Object> context) throws IOException, ESBException {
        if(task!=null)
        {
            //需要处理的任务逻辑,若日志为空直接落到本地
            String logDir = task.getLogDir()==null?"LOCAL":task.getLogDir();
            if("LOCAL".equals(logDir) && (task.getDbSql()==null || task.getDbSql().size()==0))
                return Result.ok(true);
            List<DBSql>  dbSqlArr = task.getDbSql();
            if(dbSqlArr==null || dbSqlArr.size()==0)
                new ESBException("没有配置dbSql节点");
            if(list ==null || list.size()==0)
                new ESBException("参数不能位空");
            // 获取数据源
            EsbDataSource esbDataSource = task.getDs();
            if(esbDataSource==null)
                new ESBException("没有配置具体的数据源信息");
            Connection connection = null;
            //判断是走原生JDBC连接还是直接走连接池
            if(!esbDataSource.isPool()){
                if(!StringUtil.isNoneEmpty(esbDataSource.getDriver())||!StringUtil.isNoneEmpty(esbDataSource.getUrl())||!StringUtil.isNoneEmpty(esbDataSource.getUser())||!StringUtil.isNoneEmpty(esbDataSource.getPassword()))
                    throw new ESBException("没有配置具体的数据源信息");
                connection =  InitConnection.getConnection(esbDataSource.getDriver(),esbDataSource.getUrl(),esbDataSource.getUser(),esbDataSource.getPassword());

            }else{
                DruidDataSource druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getResolvedDataSources().get(esbDataSource.getPoolKey());
                if(druidDataSource==null || druidDataSource.isClosed()){
                    druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getExtDataSource().get(esbDataSource.getPoolKey());
                }
                if(druidDataSource==null){
                    throw  new ESBException("指定的连接池无效，请检查");
                }
                try {
                    connection=druidDataSource.getConnection();
                } catch (SQLException throwables) {
                    throw new ESBException("指定的连接池无效，请检查,可能是连接已经失效"+throwables.getMessage());
                }
            }
            DbHandler dbHandler =  DbUtil.getDbHandler();
            int i =0;
            for(DBSql sql : dbSqlArr){
                i++;
                String useSql =null;
                List<Object []> argList = new ArrayList<>();
                if(!StringUtil.isNoneEmpty(sql.getSqlType())){
                    LogUtils.getInstance(this.getClass()).error("请配置task的sqlType=>U 更新，Q查询");
                    continue;
                }
                try {
                    connection.setAutoCommit(false);
                    for (Map<String,Object> map : list){
                        if(!map.containsKey("id")){
                            if(task.getIdType()==2)
                                map.put("id",BaseUtil.getLongId());
                            else
                                map.put("id", BaseUtil.getUUID());
                        }
                        if(!map.containsKey("createTime"))
                            map.put("createTime", new Date());
                        Map<String,Object> statementStr = ParamsUtils.analyJoinSql(sql.getSql(),map);
                        Object _sql = statementStr.get("sql");
                        if(!StringUtil.isNoneEmpty(useSql) && _sql!=null)
                            useSql = _sql.toString();
                        Object ps = (ArrayList<Object>)statementStr.get("params");
                        Object [] objects =null;
                        if(ps!=null)
                            objects = ((ArrayList<Object>)ps).toArray();
                        argList.add(objects);
                    }
                    if(StringUtil.isNoneEmpty(useSql) ) {
                        Object r =null;
                        Map<String,Object> resultList = new LinkedHashMap<>();
                        if(!context.containsKey(GLOBAL_TASK_PREFIX+task.getId())){
                            context.put(GLOBAL_TASK_PREFIX+task.getId(),resultList);
                        }else {
                            resultList = (Map<String, Object>) context.get(GLOBAL_TASK_PREFIX+task.getId());
                        }
                        if("U".equals(sql.getSqlType())){
                            List<List<Object []>> insertLists = Lists.partition(argList, 100);
                            for (List<Object []>  ll :insertLists){
                                r= dbHandler.batchUpdate(connection,useSql,ll);
                            }
                            connection.commit();
                        }else {
                            //不处理查询部分
                        }
                        resultList.put("data"+i,r);
                    }
                } catch (SQLException throwables) {
                    try {
                        connection.rollback();
                    } catch (SQLException e) {
                        throw new ESBException(e.getMessage());
                    }
                }finally {
                    try {

                        if(connection!=null){
                            connection.setAutoCommit(true);
                            connection.close();
                        }
                    } catch (SQLException throwables) {
                        throw new ESBException(throwables.getMessage());
                    }
                }

            }

        }
        return Result.ok(true);
    }

    private Result execTaskBiz(EsbTask task,  Map<String,Object> map) throws IOException, ESBException, SQLException {

        if(task!=null)
        {
            //需要处理的任务逻辑,若日志为空直接落到本地
            String logDir = task.getLogDir()==null?"LOCAL":task.getLogDir().toUpperCase();
            if("LOCAL".equals(logDir) && (task.getDbSql()==null || task.getDbSql().size()==0))
                return Result.ok(true);
            if("INFLUX1".equals(logDir))
                return execTaskToInfluxDb(task,map);

            List<DBSql>  dbSqlArr = task.getDbSql();
            if(dbSqlArr==null || dbSqlArr.size()==0)
                new ESBException("没有配置dbSql节点");
            if(map ==null || map.size()==0)
                new ESBException("参数不能位空");
            // 获取数据源
            EsbDataSource esbDataSource = task.getDs();
            if(esbDataSource==null)
                new ESBException("没有配置具体的数据源信息");
            //完成值对象的解析工作
            Map<String,Object> _map = null;
            Object args = task.getArgs();
            if(args ==null)
                _map =map;
            else {
                EsbMapperUtils.getMapValue((Map<String, Object>) args,map,null);
                _map = (Map<String, Object>)args;
            }
            //判断是否需要批量保存
            if(task.isBatch()){
                //从参数中获取批量的数组
                if(!StringUtil.isNoneEmpty(task.getArrArgKey()))
                    throw new ESBException("批量模式下必须指定列表的参数key=>arrArgKey");
                String key = ParamsUtils.getArgStr(task.getArrArgKey(),null);
                Object listObj = EsbMapperUtils.getValue(map,key,null,false);
                if(listObj==null)
                    throw new ESBException("列表不存在");
                List<Map<String,Object>> mapList = (List<Map<String, Object>>) listObj;
                if(mapList.size()==0)
                    throw new ESBException("列表不能是空");
                //创建列表参数
                List<Map<String,Object>> mapList1 = new ArrayList<>();
                for (Map<String,Object> field : mapList){
                    if(args ==null){
                        mapList1.add(field);
                        continue;
                    }
                    Map<String,Object> cloneMap  = new LinkedHashMap<>();
                    ((Map<String,Object>) args).forEach((k,v)->{
                        cloneMap.put(k,v);
                    });

                    EsbMapperUtils.getMapValue( cloneMap,field,null);
                    mapList1.add(cloneMap);
                }

                return execTaskBiz(task,mapList1,map);
            }

            Connection connection = null;
            //判断是走原生JDBC连接还是直接走连接池
            if(!esbDataSource.isPool()){
                if(!StringUtil.isNoneEmpty(esbDataSource.getDriver())||!StringUtil.isNoneEmpty(esbDataSource.getUrl())||!StringUtil.isNoneEmpty(esbDataSource.getUser())||!StringUtil.isNoneEmpty(esbDataSource.getPassword()))
                    throw new ESBException("没有配置具体的数据源信息");
                connection =  InitConnection.getConnection(esbDataSource.getDriver(),esbDataSource.getUrl(),esbDataSource.getUser(),esbDataSource.getPassword());

            }else{
                DruidDataSource druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getResolvedDataSources().get(esbDataSource.getPoolKey());
                if(druidDataSource==null || druidDataSource.isClosed()){
                    druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getExtDataSource().get(esbDataSource.getPoolKey());
                }
                if(druidDataSource==null){
                    throw  new ESBException("指定的连接池无效，请检查");
                }
                try {
                    connection=druidDataSource.getConnection();
                } catch (SQLException throwables) {
                    throw new ESBException("指定的连接池无效，请检查,可能是连接已经失效"+throwables.getMessage());
                }
            }

            DbHandler dbHandler =  DbUtil.getDbHandler();
            if(!_map.containsKey("id")) {
                if(task.getIdType()==2)
                    _map.put("id",BaseUtil.getLongId());
                else
                    _map.put("id", BaseUtil.getUUID());
            }
            if(!_map.containsKey("createTime"))
                _map.put("createTime", new Date());

            int n = 0;
            try {
                for(DBSql sql : dbSqlArr){
                    n++;
                    if(!StringUtil.isNoneEmpty(sql.getSqlType()))
                    {
                        LogUtils.getInstance(this.getClass()).error("请配置task的sqlType=>U 更新，Q查询");
                        continue;
                    }
                    Map<String,Object> statementStr = ParamsUtils.analyJoinSql(sql.getSql(),_map);
                    Object _sql = statementStr.get("sql");
                    Object ps = (ArrayList<Object>)statementStr.get("params");
                    Object [] objects =null;
                    if(ps!=null)
                        objects = ((ArrayList<Object>)ps).toArray();
                    if(_sql!=null) {
                        Map<String,Object> resultList = new LinkedHashMap<>();
                        if(!map.containsKey(GLOBAL_TASK_PREFIX+task.getId())){
                            map.put(GLOBAL_TASK_PREFIX+task.getId(),resultList);
                        }else {
                            resultList = (Map<String, Object>) map.get(GLOBAL_TASK_PREFIX+task.getId());
                        }
                        if("Q".equals(sql.getSqlType())){
                            List<Map<String,Object>> resultSet = dbHandler.executeQuery(connection,_sql.toString(),objects);

                            resultList.put("data"+n,resultSet);
                        }else {
                            int i = dbHandler.update(connection,_sql.toString(),objects);
                            {
                                resultList.put("data"+n,i);
                            }
                        }
                    }

                }
            }catch (Exception ex){
                throw new ESBException(ex.getMessage());
            }finally {
                if(connection!=null)
                    connection.close();
            }
        }
        return Result.ok(true);
    }

    //处理influxDB部分

    private Result execTaskToInfluxDb(EsbTask task,  Map<String,Object> map) throws IOException, ESBException {
        if(task!=null)
        {
            //需要处理的任务逻辑,若日志为空直接落到本地
            String logDir = task.getLogDir()==null?"LOCAL":task.getLogDir().toUpperCase();
            if("LOCAL".equals(logDir) && (task.getDbSql()==null || task.getDbSql().size()==0))
                return Result.ok(false);
            if(!"INFLUX1".equals(logDir))
                return Result.ok(false);
            List<DBSql>  dbSqlArr = task.getDbSql();
            if(dbSqlArr==null || dbSqlArr.size()==0)
                new ESBException("没有配置dbSql节点");
            if(map ==null || map.size()==0)
                new ESBException("参数不能位空");
            // 获取数据源
            EsbDataSource esbDataSource = task.getDs();
            if(esbDataSource==null)
                new ESBException("没有配置具体的数据源信息");
            //完成值对象的解析工作
            if(!StringUtil.isNoneEmpty(esbDataSource.getDatabase())||!StringUtil.isNoneEmpty(esbDataSource.getUrl())||!StringUtil.isNoneEmpty(esbDataSource.getUser())||!StringUtil.isNoneEmpty(esbDataSource.getPassword()))
                throw new ESBException("没有配置具体的数据源信息");
            String url =esbDataSource.getUrl();
            String db = esbDataSource.getDatabase();
            String username = esbDataSource.getUser();
            String password = esbDataSource.getPassword();

            if(!StringUtil.isNoneEmpty(url) ||!StringUtil.isNoneEmpty(db)
                    ||!StringUtil.isNoneEmpty(username) ||!StringUtil.isNoneEmpty(password))
                throw new ESBException("没有配置influxDB_v1的链接信息");
            InfluxConnection connection = new InfluxConnectionImpl(url,username,password);
            InfluxStatement statement = new InfluxStatementImpl(db,connection);

            Map<String,Object> _map = null;
            Map<String,Object> args = task.getArgs();
            Map<String,Object> tagArgs = task.getTagArgs();
            if(args ==null)
                _map =map;
            else {
                EsbMapperUtils.getMapValue( args,map,null);
                EsbMapperUtils.getMapValue(tagArgs,map,null);
                _map = args;

            }
            Map<String,Object> resultList = new LinkedHashMap<>();
            if(!map.containsKey(GLOBAL_TASK_PREFIX+task.getId())){
                map.put(GLOBAL_TASK_PREFIX+task.getId(),resultList);
            }else {
                resultList = (Map<String, Object>) map.get(GLOBAL_TASK_PREFIX+task.getId());
            }
            //判断是否需要批量保存,批量模式下不可做查询
            int i = 0;
            if(task.isBatch()){
                i++;
                if((tagArgs==null|| tagArgs.size()==0) || (args==null ||((Map<String,Object>)args).size()==0)){
                    throw new ESBException("没有给出influxDB需要的tag和field");
                }
                //从参数中获取批量的数组
                if(!StringUtil.isNoneEmpty(task.getArrArgKey()))
                    throw new ESBException("批量模式下必须指定列表的参数key=>arrArgKey");
                String key = ParamsUtils.getArgStr(task.getArrArgKey(),null);
                Object listObj = EsbMapperUtils.getValue(map,key,null,false);
                if(listObj==null)
                    throw new ESBException("列表不存在");
                List<Map<String,Object>> mapList = (List<Map<String, Object>>) listObj;
                if(mapList.size()==0)
                    throw new ESBException("列表不能是空");
                //创建列表参数
                List<InfluxBatchModel> influxData = new ArrayList<>();

                for (Map<String,Object> field : mapList){
                    Map<String,String> tagMap = new LinkedHashMap<>();
                    Map<String,Object> cloneTagMap  = new LinkedHashMap<>();
                    Map<String,Object> cloneFieldMap  = new LinkedHashMap<>();
                    InfluxBatchModel influxBatchModel = new InfluxBatchModel();

                    args.forEach((k,v)->{
                        cloneFieldMap.put(k,v);
                    });

                    tagArgs.forEach((k,v)->{
                        cloneTagMap.put(k,v);
                    });

                    EsbMapperUtils.getMapValue(cloneTagMap,field,null);
                    EsbMapperUtils.getMapValue(cloneFieldMap,field,null);
                    cloneTagMap.forEach((k,v)->{
                        tagMap.put(k,v==null?"":v.toString());
                    });
                    influxBatchModel.setTags(tagMap);
                    influxBatchModel.setFields(cloneFieldMap);
                    influxData.add(influxBatchModel);
                }
                for(DBSql sql : dbSqlArr){
                    statement.insertBatchByPoints(influxData,sql.getTableName());
                }
                resultList.put("data"+i,0);
                return  Result.ok(true);
            }

            int n = 0;
            for(DBSql sql : dbSqlArr){
                n++;
                if("U".equals(sql.getSqlType()) && (tagArgs==null|| tagArgs.size()==0|| args==null ||args.size()==0)){
                    throw new ESBException("没有给出influxDB需要的tag和field");
                }
                if("Q".equals(sql.getSqlType())){
                    Map<String, Object> statementStr = ParamsUtils.analyConcatSql(sql.getSql(), _map);
                    Object _sql = statementStr.get("sql");
                    List<Map<String, Object>> resultSet = statement.QueryV1(_sql.toString());
                    resultList.put("data"+n, resultSet);

                }else {
                    if(!StringUtil.isNoneEmpty(sql.getTableName())) {
                        throw new ESBException("没有为数据指定表");
                    }
                    Map<String,String> tag = new LinkedHashMap<>();
                    tagArgs.forEach((k,v)->{
                        tag.put(k,v==null?"":v.toString());
                    });
                    statement.insertV1(tag,_map,sql.getTableName());
                    resultList.put("data"+n,0);
                }
            }
        }
        return Result.ok(true);
    }

    private Result execLog(EsbLog log,Object args,String resourceKey) throws IOException, ESBException {
        if(log!=null)
        {
            Map<String,Object> logArgs = log.getArgs();
            if(logArgs ==null)
                logArgs = new LinkedHashMap<String,Object>();
            //需要处理的任务逻辑,若日志为空直接落到本地
            String logDir = log.getLogDir()==null?"LOCAL":log.getLogDir();
            if(!"LOCAL".equals(logDir) || StringUtil.isNoneEmpty(log.getDbSql()))
                return Result.ok(false);
            // 获取数据源
            EsbDataSource esbDataSource = log.getDs();
            if(esbDataSource==null)
                return Result.ok(false);
            Connection connection = null;
            //判断是走原生JDBC连接还是直接走连接池
            if(!esbDataSource.isPool()){
                if(!StringUtil.isNoneEmpty(esbDataSource.getDriver())||!StringUtil.isNoneEmpty(esbDataSource.getUrl())||!StringUtil.isNoneEmpty(esbDataSource.getUser())||!StringUtil.isNoneEmpty(esbDataSource.getPassword()))
                    throw new ESBException("没有配置具体的数据源信息");
                connection =  InitConnection.getConnection(esbDataSource.getDriver(),esbDataSource.getUrl(),esbDataSource.getUser(),esbDataSource.getPassword());

            }else{
                DruidDataSource druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getResolvedDataSources().get(esbDataSource.getPoolKey());
                if(druidDataSource==null || druidDataSource.isClosed()){
                    druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getExtDataSource().get(esbDataSource.getPoolKey());
                }
                if(druidDataSource==null){
                    throw  new ESBException("指定的连接池无效，请检查");
                }
                try {
                    connection=druidDataSource.getConnection();
                } catch (SQLException throwables) {
                    throw new ESBException("指定的连接池无效，请检查,可能是连接已经失效"+throwables.getMessage());
                }
            }
            DbHandler dbHandler =  DbUtil.getDbHandler();
            if(!logArgs.containsKey("id")){}
            logArgs.put("id", BaseUtil.getLongId());
            if(!logArgs.containsKey("createTime"))
                logArgs.put("createTime", new Date());
            Map<String,Object> statementStr = ParamsUtils.analyJoinSql(log.getDbSql(),logArgs);
            Object _sql = statementStr.get("sql");
            Object ps = (ArrayList<Object>)statementStr.get("params");
            Object [] objects =null;
            if(ps!=null)
                objects = ((ArrayList<Object>)ps).toArray();
            if(_sql!=null)
                dbHandler.update(connection,_sql.toString(),objects);

        }
        return Result.ok(true);
    }
}
