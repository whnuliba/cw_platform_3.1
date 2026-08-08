package com.chr.influx;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import org.influxdb.InfluxDB;
import org.influxdb.InfluxDBFactory;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * @Class InfluxConnectionImpl
 * @author: wanghao
 * @Date:2022/9/15 13:09
 * @Version 1.0
 */
public class InfluxConnectionImpl implements InfluxConnection {
    private String url;
    private String org;
    private String bucket;
    private String token;
    private String username;
    private String password;
    private String database;
    @Override
    public InfluxDBClient connect(String url, String org, String bucket, String token) {
        return null;
    }

    @Override
    public InfluxDBClient connect(String url, String token) {
        return InfluxDBClientFactory.create(url, token.toCharArray());
    }

    @Override
    public InfluxDBClient connectV1(@Nonnull String url, @Nullable String username, char[] password, @Nonnull String database, @Nullable String retentionPolicy) {
        return InfluxDBClientFactory.createV1(url,username,password,database,retentionPolicy);
    }

    @Override
    public InfluxDBClient connect() {
        return this.connect(this.url,this.token);
    }

    @Override
    public InfluxDB connectV1(String url, String username, String password) {
        return  InfluxDBFactory.connect(url, username, password);
    }

    @Override
    public InfluxDB connectV1() {
        return this.connectV1(this.url,this.username,this.password);
    }

    public InfluxConnectionImpl(String url, String token) {
         this.url = url;
         this.token = token;
    }

    public InfluxConnectionImpl(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public InfluxConnectionImpl() {
    }
}
