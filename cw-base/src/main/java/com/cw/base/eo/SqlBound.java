package com.cw.base.eo;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: SqlBound
 * @Date: Create in 11:23 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class SqlBound extends SqlBuilder{
    private String tableName;
    private String sql;
    private Map<String,Object> parameterMap;
    private List<Map<String,Object>> parameterList;
    private List<Object> parameters;
    private String orderBy;
    private Connection connection;
    private List<String> columns;
    private List<String> placeholders;
    private SqlExecuteType executeType;
    private SqlType sqlType;
    private List<SqlWhere> sqlWhere;
    private List<String> where;
    private String predicate;

    public String getPredicate() {
        return predicate;
    }

    public void setPredicate(String predicate) {
        this.predicate = predicate;
    }

    public SqlBound(String tableName, List<String> columns, Map<String,Object> parameterMap, SqlType sqlType, SqlExecuteType sqlExecuteType){
        this.tableName=tableName;
        this.columns =columns;
        this.parameterMap = parameterMap;
        this.sqlType = sqlType;
        this.executeType = sqlExecuteType;
    }

    public SqlBound(String tableName,List<String> columns,List<Map<String,Object>> parameterList,SqlType sqlType,SqlExecuteType sqlExecuteType,String sql){
        this.tableName=tableName;
        this.columns =columns;
        this.parameterList = parameterList;
        this.sqlType = sqlType;
        this.executeType = sqlExecuteType;
        this.sql = sql;
    }

    public List<Map<String, Object>> getParameterList() {
        return parameterList;
    }

    public void setParameterList(List<Map<String, Object>> parameterList) {
        this.parameterList = parameterList;
    }

    public List<String> getWhere() {
        return where;
    }

    public void setWhere(List<String> where) {
        this.where = where;
    }

    public String getTableName() {
        return tableName;
    }

    public String getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }

    public List<SqlWhere> getSqlWhere() {
        return sqlWhere;
    }

    public void setSqlWhere(List<SqlWhere> sqlWhere) {
        this.sqlWhere = sqlWhere;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public List<String> getPlaceholders() {
        return placeholders;
    }

    public void setPlaceholders(List<String> placeholders) {
        this.placeholders = placeholders;
    }

    public List<String> getColumns() {
        return columns;
    }

    public void setColumns(List<String> columns) {
        this.columns = columns;
    }

    public SqlType getSqlType() {
        return sqlType;
    }

    public void setSqlType(SqlType sqlType) {
        this.sqlType = sqlType;
    }

    public SqlExecuteType getExecuteType() {
        return executeType;
    }

    public void setExecuteType(SqlExecuteType executeType) {
        this.executeType = executeType;
    }

    public String getSql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }

    public Map<String, Object> getParameterMap() {
        return parameterMap;
    }

    public void setParameterMap(Map<String, Object> parameterMap) {
        this.parameterMap = parameterMap;
    }

    public List<Object> getParameters() {
        return parameters;
    }

    public void setParameters(List<Object> parameters) {
        this.parameters = parameters;
    }

    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }
}
