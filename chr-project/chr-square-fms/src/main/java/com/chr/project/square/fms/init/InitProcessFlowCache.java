package com.chr.project.square.fms.init;

import com.alibaba.fastjson.JSON;
import com.chr.cache.ICache;
import com.chr.cache.LocalCache;
import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.StringUtil;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.entity.CellMainData;
import com.chr.project.square.fms.entity.ProcessFlowView;
import com.chr.project.square.fms.entity.ProcessInfo;
import com.chr.project.square.fms.mapper.CellMainDataMapper;
import com.chr.project.square.fms.mapper.ProcessFlowViewMapper;
import com.chr.project.square.fms.service.CellMainDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Class
 * @author: wanghao
 * @Date: 10:22
 * @Version 1.0
 */
@Component
@Order(1)
public class InitProcessFlowCache implements CommandLineRunner {
    @Autowired
    private RedisClientService redisClientService;
    @Autowired
    private ProcessFlowViewMapper processFlowViewMapper;
    @Autowired
    private CellMainDataMapper cellMainDataMapper;
    @Override
    public void run(String... args) throws Exception {
        Object o = redisClientService.get(Constant.SYS_PARAMS_PREFIX+Constant.LOCAL_CACHE_PROCESS_PARAMS_KEY);
        if(o==null)
            return;
        String [] process = o.toString().split(",");
        LogUtils.getInstance(this.getClass()).info("开始初始化本地缓存,涉及型号:"+o.toString());
        List<CellMainData> celltypes =cellMainDataMapper.selectCellAll();
        Map<String,Long> map = celltypes.stream().collect(Collectors.toMap(CellMainData::getCellType,CellMainData::getId));
        for (String cellType : process){
            Thread.sleep(50);
            List<ProcessFlowView> processFlowView =  processFlowViewMapper.selectByCellType(cellType, Constant.RequestProcessStates.NORMAL.getValue());
            LogUtils.getInstance(this.getClass()).info("正在缓存的流程:"+ JSON.toJSONString(processFlowView));
            ICache<Object,Object> cache = LocalCache.getInstance();
            cache.set(cellType,processFlowView);
            if(map.containsKey(cellType) &&  StringUtil.isNoneEmpty(map.get(cellType))){
                LogUtils.getInstance(this.getClass()).info("继续通过ID:"+map.get(cellType)+"缓存的流程:"+ JSON.toJSONString(processFlowView));
                cache.set(map.get(cellType),processFlowView);
            }
            LogUtils.getInstance(this.getClass()).info("已经缓存的流程:"+ JSON.toJSONString(cache.get(cellType)));
        }
        LogUtils.getInstance(this.getClass()).info("缓存结束");
    }
}
