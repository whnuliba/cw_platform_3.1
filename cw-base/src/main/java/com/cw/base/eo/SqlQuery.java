package com.cw.base.eo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: SqlQuery
 * @Date: Create in 18:53 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class SqlQuery extends SqlInfo{

    private String orderBy;
    private List<SqlWhere> sqlWhere;
    private List<String> columns;



    private Map<String,Object> parameterMap;

    public Map<String, Object> getParameterMap() {
        return parameterMap;
    }

    public void setParameterMap(Map<String, Object> parameterMap) {
        this.parameterMap = parameterMap;
    }

    public List<SqlWhere> getSqlWhere() {
        return sqlWhere;
    }

    public void setSqlWhere(List<SqlWhere> sqlWhere) {
        this.sqlWhere = sqlWhere;
    }

    public List<String> getColumns() {
        return columns;
    }

    public void setColumns(List<String> columns) {
        this.columns = columns;
    }

    public String getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }
    public  SqlQuery addWhere(String column,String cond,Object add){
        if(this.sqlWhere==null) this.sqlWhere = new ArrayList<>();
        this.sqlWhere.add(new SqlWhere(column,cond,add));
        return this;
    }
    public static SqlQuery createQuery(){
        return new SqlQuery();
    }
}
