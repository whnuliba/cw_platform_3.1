package com.chr.project.square.server.service.impl;

import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.service.FmsToMesInterService;
import com.chr.project.square.server.service.BizService;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.common.RequestMesUtils;
import com.chr.project.square.tomes.pojo.Fms2MesSplitInfoPo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * ClassName BizServiceImpl
 * Description
 * Create by 王浩
 * Date 2021/9/25 19:48
 */
@Service
public class BizServiceImpl implements BizService {
    @Autowired
    private RequestMesUtils requestMesUtils;
    @Autowired
    public RedisClientService redisClientService;
    @Autowired
    public FmsToMesInterService fmsToMesInterService;
    /**
     * @Description 上报拆盘信息到MES
     * @param fms2MesSplitInfoPo
     * @return
     */
    @Override
    @Async
    public Result sendSplitMes(Fms2MesSplitInfoPo fms2MesSplitInfoPo) {
        String paramKey =   Constant.SYS_PARAMS_PREFIX+ MesConstant.KEY_PREFIX+MesConstant.FMS2MESKey.SPLIT_INFO.getValue();
        String resourceKey =MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.SPLIT_INFO);
        Result result = null;
        String jsomStr = MyObjectUtils.serialize(fms2MesSplitInfoPo);
        if(fms2MesSplitInfoPo==null ||fms2MesSplitInfoPo.getContainerNameList()==null || fms2MesSplitInfoPo.getContainerNameList().size()==0)
        {
            LogUtils.getInstance(BizServiceImpl.class).error("解盘的实际电芯不存在，可能是重复触发的");
            return Result.ok(false,"解盘的实际电芯不存在，可能是重复触发的");
        }
        try {
            Object path =redisClientService.get(paramKey);
            if(path==null) return Result.ok(false);
             result = requestMesUtils.request(path.toString(),fms2MesSplitInfoPo);
            if (!result.isSuccess())
                throw  new Exception(result.getMessage());
        }catch (Exception ex){
            LogUtils.getInstance(BizServiceImpl.class).error(ex.getMessage());
            FmsToMesInter fmsToMesInter = new FmsToMesInter();
            fmsToMesInter.setBizCode(MesConstant.FMS2MESKey.SPLIT_INFO.getValue());
            fmsToMesInter.setContent(jsomStr);
            fmsToMesInter.setResourceKey(resourceKey);
            fmsToMesInter.setSendState(MyConstant.FmsToMesStates.NO.getValue());
            fmsToMesInter.setType(MyConstant.FmsToMesTypes.YES_CACHE_TO_MES.getValue());
            String msg = result.getMessage();
            if(msg.length()>500)
               msg = msg.substring(0,450);
            fmsToMesInter.setMessage(msg);
            fmsToMesInterService.save(fmsToMesInter);
        }
        return result;
    }
}

