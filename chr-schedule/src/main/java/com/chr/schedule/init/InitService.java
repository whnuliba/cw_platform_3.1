package com.chr.schedule.init;

import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.StringUtil;
import com.chr.common.utils.LogUtils;
import com.chr.multds.dynamic.LoadDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.concurrent.*;

/**
 * @Class InitService
 * @author: wanghao
 * @Date:2022/3/29 14:48
 * @Version 1.0
 */
@Component
@Order(2)
public class InitService implements CommandLineRunner {
    @Value("${ext-datasource-code}")
    private String dsCode;

    @Autowired
    private RedisClientService redisClientService;
    @Autowired
    private LoadDataSource loadDataSource;

    @Override
    public void run(String... args) throws Exception {
        try {
            Object confs = redisClientService.hashGet(Constant.EXT_DATA_SOURCE_CACHE_KEY, dsCode);
            if (confs != null) {
                loadDataSource.loadYaml(confs.toString());
            }
        } catch (Exception ex) {
            LogUtils.getInstance(this.getClass()).error("首次启动初始化数据源失败|" + ex.getMessage());
        }
        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);
        executorService.scheduleWithFixedDelay(() -> {
            try {
                Object conf = redisClientService.hashGet(Constant.EXT_DATA_SOURCE_CACHE_KEY, dsCode);
                loadDataSource.loadYaml(conf == null ? null : conf.toString());
            } catch (Exception ex) {
                LogUtils.getInstance(this.getClass()).error("初始化数据源失败|" + ex.getMessage());
            }

        }, 10, 10, TimeUnit.SECONDS);
    }
}
