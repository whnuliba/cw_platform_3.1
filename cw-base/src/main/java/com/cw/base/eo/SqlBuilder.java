package com.cw.base.eo;

import com.chr.common.StringUtil;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: wanghao
 * @Description: SqlBuilder
 * @Date: Create in 12:39 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class SqlBuilder {
    protected void createInsertSql(SqlBound sqlBound){
        createInsertFields(sqlBound);
        List<String> columns = sqlBound.getColumns();
        List<String> placeholders = sqlBound.getPlaceholders();
        sqlBound.setSql(MessageFormat.format(SqlString.INSERT_INTO,sqlBound.getTableName(),String.join(",",columns),"("+String.join(",",placeholders)+")"));
    }

    protected void createBatchInsertSql(SqlBound sqlBound){
        createBatchInsertFields(sqlBound);
        List<String> columns = sqlBound.getColumns();
        List<String> placeholders = sqlBound.getPlaceholders();
        sqlBound.setSql(MessageFormat.format(SqlString.INSERT_INTO,sqlBound.getTableName(),String.join(",",columns),"("+String.join(",",placeholders)+")"));
    }

    protected void createUpdateSql(SqlBound sqlBound){
        createUpdateFields(sqlBound);
        List<String> columns = sqlBound.getColumns();
        List<String> where = sqlBound.getWhere();
        String whereStr = "";
        if(where!=null && where.size()>0)
            whereStr = "where " +String.join(" and ",where);
        whereStr = executePredicate(whereStr,sqlBound.getPredicate());
        sqlBound.setSql(MessageFormat.format(SqlString.UPDATE,sqlBound.getTableName(),String.join(",",columns),whereStr));
    }

    protected void createDeleteSql(SqlBound sqlBound){
        createQueryFields(sqlBound);
        List<String> columns = sqlBound.getColumns();
        List<String> where = sqlBound.getWhere();
        String whereStr = "";
        if(where!=null && where.size()>0)
            whereStr = "where " +String.join(" and ",where);
        whereStr = executePredicate(whereStr,sqlBound.getPredicate());
        sqlBound.setSql(MessageFormat.format(SqlString.DELETE_SQL,sqlBound.getTableName(),whereStr));
    }

    protected void createQuerySql(SqlBound sqlBound){
        createQueryFields(sqlBound);
        List<String> columns = sqlBound.getColumns();
        List<String> where = sqlBound.getWhere();
        String whereStr = "";
        String orderBy = "";
        if(where!=null && where.size()>0)
            whereStr = "where " +String.join(" and ",where);
        whereStr = executePredicate(whereStr,sqlBound.getPredicate());
        if(sqlBound.getOrderBy()!=null)
            orderBy = sqlBound.getOrderBy();

        switch (sqlBound.getSqlType()){
            case MYSQL:
                sqlBound.setSql(MessageFormat.format(SqlString.QUERY,String.join(",",columns),sqlBound.getTableName(),whereStr,orderBy));
                break;
            case MSSQL:
                sqlBound.setSql(MessageFormat.format(SqlString.QUERY,String.join(",",columns),sqlBound.getTableName(),whereStr,orderBy));
                break;
            case ORACLE:
                sqlBound.setSql(MessageFormat.format(SqlString.QUERY,String.join(",",columns),sqlBound.getTableName(),whereStr,orderBy));
                break;
            case ORACLE11:
                sqlBound.setSql(MessageFormat.format(SqlString.QUERY,String.join(",",columns),sqlBound.getTableName(),whereStr,orderBy));
                break;
        }
    }

    protected String executePredicate(String where,String predicate){
        if(!StringUtil.isNoneEmpty(predicate))
            return where;
        String pd = predicate.trim();
        if(!StringUtil.isNoneEmpty(where)){
            if(pd.toUpperCase().startsWith(SqlString.KeyWords.WHERE)){
                return predicate;
            }
            where = SqlString.KeyWords.WHERE + " "+predicate;
            return where;
        }
        if(pd.toUpperCase().startsWith(SqlString.KeyWords.WHERE)){
            where = where + " "+  SqlString.KeyWords.AND +" "+ predicate.trim().substring(4);
            return where;
        }
        where = where + " "+ predicate;
        return where;
    }


    protected void createPageQuerySql(SqlBound sqlBound,int left,int pageSize){
        createQueryFields(sqlBound);
        List<String> columns = sqlBound.getColumns();
        List<String> where = sqlBound.getWhere();
        String whereStr = "";
        String orderBy = "";
        if(where!=null && where.size()>0){
            if(sqlBound.getSqlType()==SqlType.ORACLE11){
                whereStr = " and " +String.join(" and ",where);
            }else{
                whereStr = " where " +String.join(" and ",where);
            }
        }
        whereStr = executePredicate(whereStr,sqlBound.getPredicate());
        if(sqlBound.getOrderBy()!=null)
            orderBy = sqlBound.getOrderBy();
        switch (sqlBound.getSqlType()){
            case MYSQL:
                sqlBound.setSql(MessageFormat.format(SqlString.MYSQL_QUERY_PAGE,String.join(",",columns),sqlBound.getTableName(),whereStr,orderBy,left+"",pageSize+""));
                break;
            case MSSQL:
                sqlBound.setSql(MessageFormat.format(SqlString.MSSQL_QUERY_PAGE,String.join(",",columns),sqlBound.getTableName(),whereStr,orderBy,left+"",pageSize+""));
                break;
            case ORACLE:
                sqlBound.setSql(MessageFormat.format(SqlString.ORACLE_QUERY_PAGE,String.join(",",columns),sqlBound.getTableName(),whereStr,orderBy,left+"",pageSize+""));
                break;
            case ORACLE11:
                sqlBound.setSql(MessageFormat.format(SqlString.ORACLE11_QUERY_PAGE,String.join(",",columns),sqlBound.getTableName(),whereStr,orderBy,left+"",(left+pageSize)+""));
                break;
        }

    }

    protected void createPageQueryCountSql(SqlBound sqlBound){
        createQueryFields(sqlBound);
        List<String> columns = sqlBound.getColumns();
        List<String> where = sqlBound.getWhere();
        String whereStr = "";
        if(where!=null && where.size()>0)
            whereStr ="where " +String.join(" and ",where);
        whereStr = executePredicate(whereStr,sqlBound.getPredicate());
        sqlBound.setSql(MessageFormat.format(SqlString.COUNT_SQL,sqlBound.getTableName(),whereStr));
    }

    private void createQueryFields(SqlBound sqlBound){
        List<String> fields = new ArrayList<>();
        List<String> where = new ArrayList<>();
        List<Object> args = new ArrayList<>();
        if(sqlBound.getSqlWhere()!=null && sqlBound.getSqlWhere().size()>0)
            sqlBound.getSqlWhere().forEach(item->{
                //判断条件是否是IN
                if(StringUtil.isNoneEmpty(item.getCondition()) && SqlCondition.IN.equals(item.getCondition().toLowerCase())){
                    if(item.getValue()==null || !(item.getValue() instanceof List))
                        return;
                    List<Object> inValues = (List<Object>) item.getValue();
                    List<String> placeholders = new ArrayList<>();
                    inValues.forEach(v->{
                        placeholders.add("?");
                        args.add(v);
                    });
                    where.add(MessageFormat.format("{0} in ({1})",item.getColumn(),String.join(",",placeholders)));
                    return;
                }
                if(StringUtil.isNoneEmpty(item.getCondition()) && SqlCondition.R_LIKE.equals(item.getCondition().toLowerCase())){
                    where.add(MessageFormat.format("{0} LIKE CONCAT(?,''%'')",item.getColumn()));
                    args.add(item.getValue());
                    return;
                }
                if(StringUtil.isNoneEmpty(item.getCondition()) && SqlCondition.L_LIKE.equals(item.getCondition().toLowerCase())){
                    where.add(MessageFormat.format("{0} LIKE CONCAT(''%'',?)",item.getColumn()));
                    args.add(item.getValue());
                    return;
                }
                if(StringUtil.isNoneEmpty(item.getCondition()) && SqlCondition.LIKE.equals(item.getCondition().toLowerCase())){
                    where.add(MessageFormat.format("{0} LIKE CONCAT(''%'',CONCAT(?,''%''))",item.getColumn()));
                    args.add(item.getValue());
                    return;
                }
                where.add(MessageFormat.format("{0} {1} ?",item.getColumn(),item.getCondition()));
                args.add(item.getValue());
            });
        sqlBound.setWhere(where);
        sqlBound.setParameters(args);
    }
    private void createUpdateFields(SqlBound sqlBound){
        List<String> fields = new ArrayList<>();
        List<String> where = new ArrayList<>();
        List<Object> args = new ArrayList<>();
        if(sqlBound.getColumns()!=null && sqlBound.getColumns().size()>0)
            sqlBound.getColumns().forEach(c->{
                if(sqlBound.getParameterMap().containsKey(c)){
                    Object val = sqlBound.getParameterMap().get(c);
                    fields.add(MessageFormat.format("{0}=?",c));
                    args.add(val);
                }
            });
        if(sqlBound.getSqlWhere()!=null && sqlBound.getSqlWhere().size()>0)
            sqlBound.getSqlWhere().forEach(item->{
                //判断条件是否是IN
                if(StringUtil.isNoneEmpty(item.getCondition()) && SqlCondition.IN.equals(item.getCondition().toLowerCase())){
                    if(item.getValue()==null || !(item.getValue() instanceof List))
                        return;
                    List<Object> inValues = (List<Object>) item.getValue();
                    List<String> placeholders = new ArrayList<>();
                    inValues.forEach(v->{
                        placeholders.add("?");
                        args.add(v);
                    });
                    where.add(MessageFormat.format("{0} in ({1})",item.getColumn(),String.join(",",placeholders)));
                    return;
                }
                if(StringUtil.isNoneEmpty(item.getCondition()) && SqlCondition.R_LIKE.equals(item.getCondition().toLowerCase())){
                    where.add(MessageFormat.format("{0} LIKE CONCAT(?,''%'')",item.getColumn()));
                    args.add(item.getValue());
                    return;
                }
                if(StringUtil.isNoneEmpty(item.getCondition()) && SqlCondition.R_LIKE.equals(item.getCondition().toLowerCase())){
                    where.add(MessageFormat.format("{0} LIKE CONCAT(''%'',?)",item.getColumn()));
                    args.add(item.getValue());
                    return;
                }
                if(StringUtil.isNoneEmpty(item.getCondition()) && SqlCondition.LIKE.equals(item.getCondition().toLowerCase())){
                    where.add(MessageFormat.format("{0} LIKE CONCAT(''%'',CONCAT(?,''%''))",item.getColumn()));
                    args.add(item.getValue());
                    return;
                }
                where.add(MessageFormat.format("{0} {1} ?",item.getColumn(),item.getCondition()));
                args.add(item.getValue());
            });
        sqlBound.setWhere(where);
        sqlBound.setParameters(args);
        sqlBound.setColumns(fields);
    }
    private void createInsertFields(SqlBound sqlBound){
        List<String> fields = new ArrayList<>();
        List<String> placeholders = new ArrayList();
        List<Object> args = new ArrayList();
        if(sqlBound.getColumns()!=null && sqlBound.getColumns().size()>0)
            sqlBound.getColumns().forEach(c->{
                if(sqlBound.getParameterMap().containsKey(c)){
                    Object val = sqlBound.getParameterMap().get(c);
                    fields.add(c);
                    placeholders.add("?");
                    args.add(val);
                    return;
                }
                fields.add(c);
                placeholders.add("?");
                args.add(null);
            });
        if(fields.size()==0){
            return;
        }
        sqlBound.setColumns(fields);
        sqlBound.setPlaceholders(placeholders);
        sqlBound.setParameters(args);
    }


    private void createBatchInsertFields(SqlBound sqlBound){
        List<Object> args = new ArrayList();
        List<String> batchPlaceholder = new ArrayList<>();
        if(sqlBound.getColumns()!=null && sqlBound.getColumns().size()>0)
            sqlBound.getColumns().forEach(c->{
                batchPlaceholder.add("?");
            });
        if(sqlBound.getParameterList()!=null && sqlBound.getParameterList().size()>0)
            sqlBound.getParameterList().forEach(item->{
                List<Object> innerOrgs = new ArrayList<>();
                sqlBound.getColumns().forEach(c->{
                    if(item.containsKey(c)){
                        Object val = item.get(c);
                        innerOrgs.add(val);
                        return;
                    }
                    innerOrgs.add(null);
                });

                args.add(innerOrgs.toArray());
            });
        if(batchPlaceholder.size()==0){
            return;
        }
        sqlBound.setPlaceholders(batchPlaceholder);
        sqlBound.setParameters(args);
    }
}
