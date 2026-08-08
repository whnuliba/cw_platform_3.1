package com.chr.schedule.init;

import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.utils.LogUtils;
import com.chr.mongodb.CustomMongodbFactory;
import com.chr.redis.CustomRedisFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @description: some desc
 * @className InitCustomRedisService
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/2 21:21
 */
@Component
@Order(3)
public class InitCustomService implements CommandLineRunner {
    @Value("${mongdb-datasource-code:custom-source}")
    private String customDsCode;
    @Autowired
    private RedisClientService redisClientService;

    @Override
    public void run(String... args) throws Exception {
        try {
            Object confs = redisClientService.hashGet(Constant.EXT_DATA_SOURCE_CACHE_KEY, customDsCode);
            if (confs != null) {
                CustomMongodbFactory.loadYaml(confs.toString());
            }
        } catch (Exception ex) {
            LogUtils.getInstance(this.getClass()).error("首次启动初始化数据源失败|" + ex.getMessage());
        }
        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);
        executorService.scheduleWithFixedDelay(() -> {
            try {
                Object conf = redisClientService.hashGet(Constant.EXT_DATA_SOURCE_CACHE_KEY, customDsCode);
                CustomMongodbFactory.loadYaml(conf == null ? null : conf.toString());
            } catch (Exception ex) {
                LogUtils.getInstance(this.getClass()).error("初始化数据源失败|" + ex.getMessage());
            }
        }, 10, 10, TimeUnit.SECONDS);
    }
}
