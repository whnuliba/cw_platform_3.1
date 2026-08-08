package com.chr.config;
import redis.clients.jedis.JedisPoolConfig;

/**
 * @description: some desc
 * @className CustomRedisConfig
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/2 19:59
 */
public class CustomRedisConfig {
    private JedisPoolConfig pool;
    private String host;
    private Integer port;

    public JedisPoolConfig getPool() {
        return pool;
    }

    public void setPool(JedisPoolConfig pool) {
        this.pool = pool;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }
}
