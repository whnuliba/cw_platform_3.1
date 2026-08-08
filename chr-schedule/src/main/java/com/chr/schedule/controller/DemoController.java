package com.chr.schedule.controller;

import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.influx.InfluxConnection;
import com.chr.influx.InfluxConnectionImpl;
import com.chr.influx.InfluxStatement;
import com.chr.influx.InfluxStatementImpl;
import com.chr.schedule.dto.DemoEntity;
import com.chr.schedule.esb.RegisterModel;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Class DemoController
 * @author: wanghao
 * @Date:2022/9/27 11:24
 * @Version 1.0
 */
@RestController
@RequestMapping("/task-demo")
public class DemoController {
    @PostMapping("/guest/test")
    public ResponseEntity test(@RequestBody Request<DemoEntity> data){
        return ResponseEntity.success(data);
    }
    @PostMapping("/guest/model")
    public ResponseEntity model(@RequestBody RegisterModel data){
        return ResponseEntity.success(data);
    }
    @PostMapping("/guest/influx1")
    public ResponseEntity influxDb1(){

        //InfluxDBClient client = InfluxDBClientFactory.createV1("http://10.3.8.130:8086", "wanghao","123456".toCharArray(),"test","");
        // List<FluxTable> table = client.getQueryApi().query("select * from table");

        //InfluxDB influxDB = InfluxDBFactory.connect("http://10.3.8.130:8086", "wanghao", "123456");
        // QueryResult result= influxDB.query(new Query("select * from table", "test"));


        InfluxConnection connection = new InfluxConnectionImpl("http://10.3.8.130:8086","wanghao","123456");
        InfluxStatement statement = new InfluxStatementImpl("test",connection);

        String sql = "insert add_test,name=caiqing01,phone=110 user_id=20,email=\"caiqing@126.com\"";

        return ResponseEntity.success(statement.QueryV1("select * from table"));
    }
}
