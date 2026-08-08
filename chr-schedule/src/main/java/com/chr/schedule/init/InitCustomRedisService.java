package com.chr.schedule.init;

import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.utils.LogUtils;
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
public class InitCustomRedisService implements CommandLineRunner {
    @Value("${redis-datasource-code}")
    private String redisDsCode;
    @Autowired
    private RedisClientService redisClientService;

    @Override
    public void run(String... args) throws Exception {
        try {
            Object confs = redisClientService.hashGet(Constant.EXT_DATA_SOURCE_CACHE_KEY, redisDsCode);
            if (confs != null) {
                CustomRedisFactory.loadYaml(confs.toString());
            }
        } catch (Exception ex) {
            LogUtils.getInstance(this.getClass()).error("首次启动初始化Redis数据源失败|" + ex.getMessage());
        }
        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);
        executorService.scheduleWithFixedDelay(() -> {
            try {
                Object conf = redisClientService.hashGet(Constant.EXT_DATA_SOURCE_CACHE_KEY, redisDsCode);
                CustomRedisFactory.loadYaml(conf == null ? null : conf.toString());
            } catch (Exception ex) {
                LogUtils.getInstance(this.getClass()).error("初始化Redis数据源失败|" + ex.getMessage());
            }
        }, 10, 10, TimeUnit.SECONDS);
    }
}
