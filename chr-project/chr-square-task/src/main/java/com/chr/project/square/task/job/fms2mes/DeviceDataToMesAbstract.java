package com.chr.project.square.task.job.fms2mes;

import com.alibaba.fastjson.JSON;
import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.communication.http.HttpUtil;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.FmsToMesInterService;
import com.chr.project.square.fms.service.OrderInfoService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.task.job.fms2mes.out.ChargeOutDataToMesJob;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.result.EveMesResponse;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * ClassName DeviceDataToMesAbslute
 * Description
 * Create by 王浩
 * Date 2021/9/23 18:45
 */
public abstract class DeviceDataToMesAbstract<T> extends TaskJob {
    @Autowired
    public HttpUtil httpUtil;
    @Autowired
     public RedisClientService redisClientService;
    @Autowired
    public  CellUploadService cellUploadService;
    @Autowired
    public  ProcessFlowService processFlowService;
    @Autowired
    public  OrderInfoService orderInfoService;
    @Autowired
    public  FmsToMesInterService fmsToMesInterService;

    public void sendData(String key,T jsonData,FmsToMesInter fmsToMesInter) {
        String url = getUrl();
        sendData(key,jsonData,fmsToMesInter,url);
    }

    public void sendData(String key,T jsonData,FmsToMesInter fmsToMesInter,String url){
        Map<String, String> map = new HashMap<>();
        //FmsToMesInter fmsToMesInter = fmsToMesInterService.selectByResourceKey(key);
        if(fmsToMesInter!=null && fmsToMesInter.getSendState()==MyConstant.FmsToMesStates.OK.getValue()){
            try{
                redisClientService.del(key);
            }catch (Exception exception){
                LogUtils.getInstance(ChargeOutDataToMesJob.class).error(exception.getMessage());
            }
            return;
        }
        if(fmsToMesInter==null ) fmsToMesInter = new FmsToMesInter();
        fmsToMesInter.setType(MyConstant.FmsToMesTypes.YES_CACHE_TO_MES.getValue());
        String json = null;
        String jsonStr = JSON.toJSONString(jsonData);
        String msg = "";
        long startTime = System.currentTimeMillis();
        long endTime = 0;
        try {
            json = httpUtil.post(url, map,jsonData);
            EveMesResponse  eveMesResponse = JSON.parseObject(json,EveMesResponse.class);
            fmsToMesInter.setBizCode(getPathCode());
            fmsToMesInter.setContent(jsonStr);
            fmsToMesInter.setResourceKey(key);
            msg =eveMesResponse.getMessage();
            endTime = System.currentTimeMillis();
            if(eveMesResponse.isSuccess()){
                redisClientService.del(key);
                fmsToMesInter.setSendState(MyConstant.FmsToMesStates.OK.getValue());
            }else{
                fmsToMesInter.setSendState(MyConstant.FmsToMesStates.CACHE_TRG.getValue());
                if(msg!=null && msg.length()>500)
                    msg=msg.substring(0,500);
                fmsToMesInter.setMessage(msg);
            }
        }catch (Exception ex){
            endTime = System.currentTimeMillis();
            LogUtils.getInstance(DeviceDataToMesAbstract.class).error(ex.getMessage());
            fmsToMesInter.setBizCode(getPathCode());
            fmsToMesInter.setContent(jsonStr);
            fmsToMesInter.setResourceKey(key);
            fmsToMesInter.setSendState(MyConstant.FmsToMesStates.CACHE_TRG.getValue());
            msg = ex.getMessage();
            if(ex.getMessage()!=null && ex.getMessage().length()>500)
                msg=ex.getMessage().substring(0,500);
            fmsToMesInter.setMessage(msg);
            fmsToMesInter.setMessage(ex.getMessage());
        }
        fmsToMesInter.setPostTime((endTime-startTime)+"");
        fmsToMesInterService.save(fmsToMesInter);
    }
    public List<String> getCacheKeys(){
        String prefix =MesConstant.KEY_PREFIX+getPathCode();
        Set<String> keys= redisClientService.keys(prefix+"*");
        return new ArrayList(keys);
    }
    private String getUrl() {
        String code = getPathCode();
        String key = Constant.SYS_PARAMS_PREFIX+MesConstant.KEY_PREFIX+code;
        Object path =redisClientService.get(key);
        if(path!=null)
            return path.toString();
        //是查库还是查换成，在此确定
        return "";
    }
    public Result<FmsToMesInter> cancelPost(String key, int num){
        FmsToMesInter fmsToMesInter = fmsToMesInterService.selectByResourceKey(key);
        if(null!=fmsToMesInter && null!=fmsToMesInter.getPostCount() && fmsToMesInter.getPostCount()>=num) {
            fmsToMesInterService.updateSendStateByResourceKey(MyConstant.FmsToMesStates.NO.getValue(),fmsToMesInter.getId() );
            try{
                redisClientService.del(key);
            }catch (Exception ex){
                fmsToMesInterService.updateSendStateByResourceKey(MyConstant.FmsToMesStates.CACHE_TRG.getValue(),fmsToMesInter.getId() );
            }
            return Result.ok(true,fmsToMesInter);
        }
        return Result.ok(false,fmsToMesInter);
    }
    public abstract String getPathCode();
}
