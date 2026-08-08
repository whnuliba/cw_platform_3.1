package com.chr.chrauthcenter.demo;

import com.chr.cache.RedisClientService;
import com.chr.common.result.ResponseEntity;
import com.chr.influx.InfluxConnection;
import com.chr.influx.InfluxConnectionImpl;
import com.chr.influx.InfluxStatement;
import com.chr.influx.InfluxStatementImpl;
import com.influxdb.annotations.Column;
import com.influxdb.annotations.Measurement;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.WriteApi;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.query.FluxTable;
import org.influxdb.InfluxDB;
import org.influxdb.InfluxDBFactory;
import org.influxdb.dto.Query;
import org.influxdb.dto.QueryResult;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author wanghao
 * @date 2021/7/26 13:24
 * VERSION 1.0
 */
@RestController
@RequestMapping("/mydemo")
public class MyDemoController {
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private RedisClientService redisClientService;
    @PostMapping("/test")
    public String postTest() {
        //redissonClient.
        RLock lock =redissonClient.getLock("CreateTaskKey");
        redisClientService.set("caiqing","caiqing");
        try {
            if(lock.tryLock(5,10, TimeUnit.SECONDS)) {
               try{

                   System.out.println("111");
               }catch (Exception ex){
               }finally {
                   lock.unlock();
               }
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return "hello world";
    }
   @PostMapping("influx")
   public ResponseEntity influxDb(){
       // You can generate a Token from the "Tokens Tab" in the UI
       String token = "DjFtE6-AvbUWXGh4FLRBQRqGuSpFpDfAPOQe0zow_DC4TRYZoYLbOypBclAkN78i6i7J-fs5ysNMbBTVGM_uyw==";
       String bucket = "wanghao";
       String org = "wanghao";

       InfluxDBClient client = InfluxDBClientFactory.create("http://10.2.200.219:8086", token.toCharArray());


       String data = "mem,host=host1 used_percent=23.43234543";
       try (WriteApi writeApi = client.getWriteApi()) {
           writeApi.writeRecord(bucket, org, WritePrecision.NS, data);
       }

       //采用entity写入
       Mem mem = new Mem();
       mem.host = "host1";
       mem.used_percent = 23.43234543;
       mem.time = Instant.now();

       try (WriteApi writeApi = client.getWriteApi()) {
           writeApi.writeMeasurement(bucket, org, WritePrecision.NS, mem);
       }

       String query = String.format("from(bucket: \"%s\") |> range(start: -1h)", bucket);
       List<FluxTable> tables = client.getQueryApi().query(query, org);
      return null;
   }

    @PostMapping("influx1")
    public ResponseEntity influxDb1(){

        //InfluxDBClient client = InfluxDBClientFactory.createV1("http://10.3.8.130:8086", "wanghao","123456".toCharArray(),"test","");
       // List<FluxTable> table = client.getQueryApi().query("select * from table");

        //InfluxDB influxDB = InfluxDBFactory.connect("http://10.3.8.130:8086", "wanghao", "123456");
       // QueryResult result= influxDB.query(new Query("select * from table", "test"));


        InfluxConnection connection = new InfluxConnectionImpl("http://10.3.8.130:8086","wanghao","123456");
        InfluxStatement statement = new InfluxStatementImpl("test",connection);

       // String sql = "insert add_test,name=caiqing01,phone=110 user_id=20,email=\"caiqing@126.com\"";
        //statement.insertV1(sql);

        return ResponseEntity.success(statement.QueryV1("select * from table"));
    }
    @PostMapping("influx2")
   public ResponseEntity influx2(){
       String token = "DjFtE6-AvbUWXGh4FLRBQRqGuSpFpDfAPOQe0zow_DC4TRYZoYLbOypBclAkN78i6i7J-fs5ysNMbBTVGM_uyw==";
       String bucket = "wanghao";
       String org = "wanghao";
       String url = "http://10.2.200.219:8086";
       InfluxStatement influxStatement = new InfluxStatementImpl(url,org,bucket,token);
       String query = String.format("from(bucket: \"%s\") |> range(start: -1h)", bucket);
        return  ResponseEntity.success(influxStatement.fluxQuery(query));
   }



    @Measurement(name = "mem")
    public static class Mem {
        @Column(tag = true)
        String host;
        @Column
        Double used_percent;
        @Column(timestamp = true)
        Instant time;
    }
}
