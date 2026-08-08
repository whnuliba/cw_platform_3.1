package com.chr.influx;

import com.influxdb.client.InfluxDBClient;
import org.influxdb.InfluxDB;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * @Class InfluxConnection
 * @author: wanghao
 * @Date:2022/9/15 13:03
 * @Version 1.0
 */
public interface InfluxConnection {
    InfluxDBClient connect(String url,String org,String bucket,String token);
    InfluxDBClient connect(String url,String token);
    InfluxDBClient connectV1(@Nonnull String url, @Nullable String username, char[] password, @Nonnull String database, @Nullable String retentionPolicy);
    InfluxDBClient connect();
    InfluxDB connectV1(String url,String username,String password);
    InfluxDB connectV1();
}
