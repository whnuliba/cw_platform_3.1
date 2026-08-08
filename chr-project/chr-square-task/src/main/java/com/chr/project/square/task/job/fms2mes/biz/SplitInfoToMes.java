package com.chr.project.square.task.job.fms2mes.biz;

import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.FmsToMesInterService;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.common.RequestMesUtils;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * ClassName SplitInfoToMes
 * Description 上报MES 拆盘信息
 * Create by 王浩
 * Date 2021/9/25 19:27
 */
public class SplitInfoToMes extends TaskJob {

    @Autowired
    private RequestMesUtils requestMesUtils;
    @Autowired
    public RedisClientService redisClientService;
    @Autowired
    public FmsToMesInterService fmsToMesInterService;

    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {
        String paramKey = Constant.SYS_PARAMS_PREFIX + MesConstant.KEY_PREFIX + MesConstant.FMS2MESKey.SPLIT_INFO.getValue();
        Result result = null;
        List<FmsToMesInter> fmsToMesInterList = fmsToMesInterService.getAllByBizCode(MesConstant.FMS2MESKey.SPLIT_INFO.getValue());
        for (int i = 0; i < fmsToMesInterList.size(); i++) {
            try {
                Object path = redisClientService.get(paramKey);
                if (path == null) return;
                result = requestMesUtils.request(path.toString(), fmsToMesInterList.get(i).getContent());
                if (!result.isSuccess())
                    throw new Exception(result.getMessage());
                fmsToMesInterService.deleteByResourceKey(
                        fmsToMesInterList.get(i).getResourceKey()
                );
            } catch (Exception ex) {
                FmsToMesInter fmsToMesInter = fmsToMesInterList.get(i);
                fmsToMesInter.setMessage(result.getMessage());
                fmsToMesInter.setSendState(MyConstant.FmsToMesStates.NO.getValue());
                fmsToMesInterService.edit(fmsToMesInter);
            }
        }
    }


}
