package com.chr.influx;

import com.influxdb.annotations.Column;
import com.influxdb.annotations.Measurement;
import com.influxdb.client.WriteApi;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.query.FluxTable;
import org.influxdb.InfluxDB;
import org.influxdb.dto.BatchPoints;
import org.influxdb.dto.Point;
import org.influxdb.dto.Query;
import org.influxdb.dto.QueryResult;

import java.lang.reflect.Field;
import java.util.*;

/**
 * @Class InfluxStatementImpl
 * @author: wanghao
 * @Date:2022/9/15 13:20
 * @Version 1.0
 */
public class InfluxStatementImpl implements InfluxStatement{
    private String url;
    private String org;
    private String bucket;
    private String token;
    private String database;
    private InfluxConnection connection;
    @Override
    public List<Map<String, Object>> fluxQuery(String fluxQl) {
        List<Map<String, Object>> data = new ArrayList<>();
        List<FluxTable> tables = connection.connect().getQueryApi().query(fluxQl, org);
        if(tables == null || tables.size()==0)
            return new ArrayList<>();
        FluxTable fluxTable = tables.get(0);
        fluxTable.getRecords().forEach(c->{
            data.add(c.getValues());
        });
        return data;
    }

    @Override
    public void write(String data) {
        try (WriteApi writeApi = connection.connect().getWriteApi()) {
            writeApi.writeRecord(bucket, org, WritePrecision.NS, data);
        }catch (Exception ex){
            throw new RuntimeException(ex);
        }
    }

    @Override
    public void writePojo(Object data) {

        try (WriteApi writeApi = connection.connect().getWriteApi()) {
            writeApi.writeMeasurement(bucket, org, WritePrecision.NS, data);
        }catch (Exception ex){
            throw new RuntimeException(ex);
        }
    }

    @Override
    public List<Map<String, Object>> QueryV1(String command) {
        QueryResult result= connection.connectV1().query(new Query(command, database));
        List<Map<String, Object>> data = new ArrayList<>();
        List<QueryResult.Result> resultList = result.getResults();
        if(resultList==null || resultList.size()==0)
            return Arrays.asList();
        List<QueryResult.Series> seriesList =  resultList.get(0).getSeries();
        if(seriesList==null || seriesList.size()==0)
            return Arrays.asList();
        List<String> columns = seriesList.get(0).getColumns();
        List<List<Object>> values =seriesList.get(0).getValues();
        values.forEach(vals ->{
            Map<String, Object> map = new LinkedHashMap<>();
            for (int i = 0;i<columns.size();i++){
                map.put(columns.get(i),vals.get(i));
            }
            data.add(map);
        });
        return data;
    }

    @Override
    public void insertV1(Map<String, String> tags, Map<String, Object> fields, String measurement) {
        Point.Builder builder = Point.measurement(measurement);
        builder.tag(tags);
        builder.fields(fields);
        connection.connectV1().write(database, "", builder.build());
    }
    @Override
    public void insertBatchByRecords(List<?> records) {
        List<String> lines = new ArrayList<String>();
        records.forEach(record->{
            Class<?> clasz = record.getClass();
            //获取度量
            Measurement measurement = clasz.getAnnotation(Measurement.class);
            //构建
            Point.Builder builder = Point.measurement(measurement.name());
            Field[] fieldArray = clasz.getDeclaredFields();
            Column column = null;
            for(Field field : fieldArray){
                try {
                    column = field.getAnnotation(Column.class);
                    //设置属性可操作
                    field.setAccessible(true);
                    if(column.tag()){
                        //tag属性只能存储String类型
                        builder.tag(column.name(), field.get(record).toString());
                    }else{
                        //设置field
                        if(field.get(record) != null){
                            builder.addField(column.name(), field.get(record).toString());
                        }
                    }
                } catch (IllegalArgumentException | IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
            lines.add(builder.build().lineProtocol());
        });
        connection.connectV1().write(lines);
    }

    @Override
    public void insertBatchByPoints(List<?> records) {
        BatchPoints batchPoints = BatchPoints.database(database)
                .consistency(InfluxDB.ConsistencyLevel.ALL)
                .build();
        records.forEach(record->{
            Class<?> clasz = record.getClass();
            //获取度量
            Measurement measurement = clasz.getAnnotation(Measurement.class);
            //构建
            Point.Builder builder = Point.measurement(measurement.name());
            Field[] fieldArray = clasz.getDeclaredFields();
            Column column = null;
            for(Field field : fieldArray){
                try {
                    column = field.getAnnotation(Column.class);
                    //设置属性可操作
                    field.setAccessible(true);
                    if(column.tag()){
                        //tag属性只能存储String类型
                        builder.tag(column.name(), field.get(record).toString());
                    }else{
                        //设置field
                        if(field.get(record) != null){
                            builder.addField(column.name(), field.get(record).toString());
                        }
                    }
                } catch (IllegalArgumentException | IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
            batchPoints.point(builder.build());
        });
        connection.connectV1().write(batchPoints);
    }

    @Override
    public void insertBatchByPoints(List<InfluxBatchModel> data, String measurement) {
        BatchPoints batchPoints = BatchPoints.database(database)
                .consistency(InfluxDB.ConsistencyLevel.ALL)
                .build();
        data.forEach(record->{
            Class<?> clasz = record.getClass();
            //获取度量
            //构建
            Point.Builder builder = Point.measurement(measurement);
            builder.tag(record.getTags());
            builder.fields(record.getFields());
            batchPoints.point(builder.build());
        });
        connection.connectV1().write(batchPoints);
    }

    public InfluxStatementImpl(String database, InfluxConnection connection) {
        this.database = database;
        this.connection = connection;
    }

    public InfluxStatementImpl(String url, String org, String bucket, String token) {
        this.org = org;
        this.token = token;
        this.bucket=bucket;
        this.url = url;
        connection = new InfluxConnectionImpl(url,token);
    }

    public InfluxStatementImpl() {
    }
}
