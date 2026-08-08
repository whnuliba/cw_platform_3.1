package com.chr.schedule.entity;

import com.chr.data.mongodb.MdQuery;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Class ReportScript
 * @author: wanghao
 * @Date:2022/3/8 19:03
 * @Version 1.0
 */
public class ReportScript {
    private String bizCode;
    private String id;
    private String sql;

    private String collectionName;

    private String orderBy;

    private boolean asc;

    private String totalSql;
    private String where;
    private List<Object> args;
    private String [] title;
    private String dbType;
    private int pageSize;
    private int current;   //当前第几页
    private int total; //总条数
    private Map<String,Object> parameters;
    private int paramType;
    private String dynamicDataSource;
    private Map<String,String> properties;

    private List<MdQuery> whereis;

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public int getParamType() {
        return paramType;
    }

    public void setParamType(int paramType) {
        this.paramType = paramType;
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }

    public String getTotalSql() {
        return totalSql;
    }

    public void setTotalSql(String totalSql) {
        this.totalSql = totalSql;
    }

    public String getWhere() {
        return where;
    }

    public void setWhere(String where) {
        this.where = where;
    }

    public List<Object> getArgs() {
        return args;
    }

    public void setArgs(List<Object> args) {
        this.args = args;
    }

    public String[] getTitle() {
        return title;
    }

    public void setTitle(String[] title) {
        this.title = title;
    }

    public String getDbType() {
        return dbType;
    }

    public void setDbType(String dbType) {
        this.dbType = dbType;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getCurrent() {
        return current-1;
    }

    public void setCurrent(int current) {
        this.current = current;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public String getDynamicDataSource() {
        return dynamicDataSource;
    }

    public void setDynamicDataSource(String dynamicDataSource) {
        this.dynamicDataSource = dynamicDataSource;
    }

    public Map<String, String> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, String> props) {
        this.properties = props;
    }

    public List<MdQuery> getWhereis() {
        return whereis;
    }

    public void setWhereis(List<MdQuery> whereis) {
        this.whereis = whereis;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(String collectionName) {
        this.collectionName = collectionName;
    }

    public String getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }

    public boolean isAsc() {
        return asc;
    }

    public void setAsc(boolean asc) {
        this.asc = asc;
    }
}
