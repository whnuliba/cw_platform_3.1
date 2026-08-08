package com.chr.task.job;

import com.alibaba.fastjson.JSON;
import com.chr.common.HttpRequestEntity;
import com.chr.common.StringUtil;
import com.chr.common.utils.LogUtils;
import com.chr.communication.http.HttpUtil;
import com.chr.schedule.entity.ScheduleJob;
import com.chr.schedule.entity.TaskEsbScripts;
import com.chr.schedule.mapper.ScheduleJobMapper;
import com.chr.schedule.service.TaskEsbScriptsService;
import com.eclipsesource.v8.V8;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: wanghao
 * @Description: DispatcherJob
 * @Date: Create in 9:50 2024/10/17
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
@DisallowConcurrentExecution
public abstract class DispatcherJob implements Job {
    @Autowired
    private ScheduleJobMapper scheduleJobMapper;
    @Autowired
    private  TaskEsbScriptsService taskEsbScriptsService;
    public static ConcurrentHashMap<String, V8> _V8ScriptEngine = new ConcurrentHashMap<String, V8>();
    public static ConcurrentHashMap<String, HttpRequestEntity> _HttpRequestEntity = new ConcurrentHashMap<String, HttpRequestEntity>();
    public static ConcurrentHashMap<String, String> _Parameters= new ConcurrentHashMap<String, String>();
    public static ConcurrentHashMap<String, String> _Ticket = new ConcurrentHashMap<String, String>();
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        try{
            JobDataMap jobDataMap = jobExecutionContext.getMergedJobDataMap();
            Object scheduleType = jobDataMap.get("ScheduleType");
            Object scheduleCode = jobDataMap.get("ScheduleCode");
            Object scheduleGrpCode = jobDataMap.get("ScheduleGrpCode");
            Object businessCode = jobDataMap.get("BusinessCode");
            ScheduleJob scheduleJob = new ScheduleJob();
            if(jobDataMap.containsKey("task")){
                 Object task = jobDataMap.get("task");

                 scheduleJob = JSON.parseObject(task.toString(),ScheduleJob.class);
            }else{
                scheduleJob.setBusinessCode(businessCode==null?"":businessCode.toString());
                scheduleJob.setScheduleCode(scheduleCode==null?"":scheduleCode.toString());
                scheduleJob.setScheduleGrpCode(scheduleGrpCode==null?"":scheduleGrpCode.toString());
                scheduleJob.setScheduleType(scheduleType==null?"":scheduleType.toString());
            }
            scheduleJob  = scheduleJobMapper.selectByGrpAndCode(scheduleJob.getScheduleCode(),scheduleJob.getScheduleGrpCode());
            TaskEsbScripts taskEsbScripts = taskEsbScriptsService.selectScriptByTaskId(scheduleJob.getId());
            String key = scheduleJob.getScheduleGrpCode()+":"+scheduleJob.getScheduleCode();
            if(StringUtil.isNoneEmpty(taskEsbScripts.getScriptText())){
                if(_V8ScriptEngine.containsKey(key)){
                    V8 _runtime = _V8ScriptEngine.get(key);
                    try{
                        _runtime.release();
                    }catch (Exception ex){
                        LogUtils.getInstance(DispatcherJob.class).error(ex.getMessage());
                    }
                }
                V8 runtime  = V8.createV8Runtime();
                runtime.executeScript(taskEsbScripts.getScriptText());
                _V8ScriptEngine.put(key,runtime);
                parseApiArguments(scheduleJob);
            }
            execute(jobExecutionContext,scheduleJob);
        }catch (Exception ex){
            LogUtils.getInstance(DispatcherJob.class).error(ex.getMessage());
            return;
        }


    }
    protected abstract void execute(JobExecutionContext jobExecutionContext,ScheduleJob scheduleJob);
    public abstract String originalData(ScheduleJob scheduleModule);
    public String convertResponse(ScheduleJob scheduleJob,String args){

        String key = scheduleJob.getScheduleGrpCode()+":"+scheduleJob.getScheduleCode();
        try
        {
            V8 runtime = _V8ScriptEngine.get(key);
            String result = (String) runtime.executeJSFunction("parseResponseMsg",args);
            if(!StringUtil.isNoneEmpty(result))
                return null;
            return  result;
        }
        catch (Exception ex)
        {
            LogUtils.getInstance(DispatcherJob.class).error("DispatcherJob Parameters Parse Error: "+ex.getMessage());
        }
        return null;
    }
    public String convertMessage(ScheduleJob scheduleJob) {
        String key = scheduleJob.getScheduleGrpCode()+":"+scheduleJob.getScheduleCode();
        try
        {
            String ori =  originalData(scheduleJob);
            V8 runtime = _V8ScriptEngine.get(key);
            String result = (String) runtime.executeJSFunction("parseRequestMsg",ori);
            if(!StringUtil.isNoneEmpty(result))
                return null;
            return  result;
        }
        catch (Exception ex)
        {
            LogUtils.getInstance(DispatcherJob.class).error("DispatcherJob Parameters Parse Error: "+ex.getMessage());
        }
        return null;
    }

    public void parseApiArguments(ScheduleJob scheduleJob){
        try {
            String key = scheduleJob.getScheduleGrpCode()+":"+scheduleJob.getScheduleCode();
            if(!_V8ScriptEngine.containsKey(key)){
                return ;
            }
            V8 runtime = _V8ScriptEngine.get(key);
            String result = (String) runtime.executeJSFunction("apiArguments");
            if(!StringUtil.isNoneEmpty(result))
                return ;
            HttpRequestEntity httpRequestEntity = JSON.parseObject(result,HttpRequestEntity.class);
            _HttpRequestEntity.put(key,httpRequestEntity);
        }catch (Exception ex){
            LogUtils.getInstance(DispatcherJob.class).error(ex.getMessage());
        }

    }

    public String toDispatcher(ScheduleJob scheduleJob,String args){
        String key = scheduleJob.getScheduleGrpCode()+":"+scheduleJob.getScheduleCode();
        if(!_HttpRequestEntity.containsKey(key))
            return null;
        HttpRequestEntity http = _HttpRequestEntity.get(key);
        //String url, String json,Map<String,String> headers,int timeout
        String res = HttpUtil.doPost(http.getUri(),args,http.getHeader(),http.getTimeout());
        return  res;
    }

}
