package com.chr.project.square.task.job.fms2mes.biz;

import com.chr.cache.RedisClientService;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.service.FmsToMesInterService;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.common.RequestMesUtils;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

public class ErrorJobDbReloadWireRedis extends TaskJob {

    @Autowired
    public RedisClientService redisClientService;
    @Autowired
    public FmsToMesInterService fmsToMesInterService;
    @Autowired
    private RequestMesUtils requestMesUtils;


    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {
        FmsToMesInter fmsToMesInter = new FmsToMesInter();
        int type = MyConstant.FmsToMesTypes.YES_CACHE_TO_MES.getValue();
        fmsToMesInter.setType(MyConstant.FmsToMesTypes.YES_CACHE_TO_MES.getValue());
        List<Integer> sendState = new ArrayList<Integer>();
        sendState.add(MyConstant.FmsToMesStates.WAIT.getValue());
        sendState.add(MyConstant.FmsToMesStates.NO.getValue());
        List<FmsToMesInter> wireRedis = fmsToMesInterService.getAllErrorNotWireRedis(type, sendState);
        wireRedis.stream().forEach(item -> {
            Result result = null;
            /**捕获是否写入REDIS，未写入的话修改异常状态*/
            try {
                if (item.getSendState() == MyConstant.FmsToMesStates.WAIT.getValue()) {
                    redisClientService.set(
                            item.getResourceKey(),
                            item.getContent(),
                            60 * 60 * 24 * 3);
                    fmsToMesInterService.deleteByResourceKey(item.getResourceKey());
                } else {
                    if (item.getPostCount() == null || item.getPostCount() <= 10) {
                        String jsonKey = "SYS_PARAMS_" + MesConstant.KEY_PREFIX + item.getBizCode();
                        Object path = redisClientService.get(jsonKey);
                        if (path != null) {
                            result = requestMesUtils.requestStr(path.toString(), item.getContent());
                            if (!result.isSuccess())
                                throw new Exception(result.getMessage());
                            fmsToMesInterService.deleteByResourceKey(
                                    item.getResourceKey()
                            );
                        }
                    }
                }
            } catch (Exception e) {
                item.updateInit();
                item.setMessage(e.getMessage().length() > 500 ? e.getMessage().substring(0, 500) : e.getMessage());
                fmsToMesInterService.edit(item);
            }
        });
    }
}
