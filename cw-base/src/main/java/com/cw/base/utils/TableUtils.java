package com.cw.base.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.chr.base.BaseUtil;
import com.chr.cache.RedisClientService;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.CurrentUserHolder;
import com.chr.common.CurrentUserInfoHolder;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.utils.MapUtils;
import com.chr.jdbc.DbHandler;
import com.chr.jdbc.DbUtil;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.chr.sso.entity.ColumnRoleList;
import com.chr.sso.entity.FieldRoleAuthority;
import com.chr.sso.utils.SSOUtils;
import com.cw.base.Annotation.CwTable;
import com.cw.base.config.GlobalMainConfig;
import com.cw.base.eo.SqlString;
import com.cw.base.eo.SqlType;
import com.cw.base.model.BaseFields;
import com.cw.base.model.ComponentBaseEntity;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: wanghao
 * @Description: TableUtils
 * @Date: Create in 9:58 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */

public class TableUtils {
    public static String getTableNameByAnnotation(Class<?> clazz){
        CwTable annotation = clazz.getAnnotation(CwTable.class);
        if(annotation==null)
            throw new BussinessException("01:没有定义表名注解");
        String name = annotation.value();
        if(!StringUtil.isNoneEmpty(name))
            throw new BussinessException("02:没有定义表名注解");
        return name;
    }

    public static String getCommentByAnnotation(Class<?> clazz){
        CwTable annotation = clazz.getAnnotation(CwTable.class);
        if(annotation==null)
            throw new BussinessException("01:没有定义表名注解");
        String name = annotation.comment();
        if(!StringUtil.isNoneEmpty(name))
            name=getTableNameByAnnotation(clazz);
        return name;
    }

    public static boolean getAuthByAnnotation(Class<?> clazz){
        CwTable annotation = clazz.getAnnotation(CwTable.class);
        if(annotation==null)
            return false;
        //throw new BussinessException("01:没有定义表名注解");
        boolean name = annotation.authority();
        return name;
    }

    public static SqlType getSqlTypeByAnnotation(Class<?> clazz){
        CwTable annotation = clazz.getAnnotation(CwTable.class);
        if(annotation==null)
            return SqlType.MYSQL;
        SqlType sqlType = annotation.sqlType();
        if(sqlType==null)
            return null;
        return sqlType;
    }

//    public static List<String> getColumns(String tableName,Class<? extends ComponentBaseEntity> entity){
//        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
//        if(stackTraceElements.length>3){
//
//        }
//        return null;
//    }

    public static List<String> getColumns(String tableName,boolean isAuth){
        List<String> columns = new ArrayList<>();
        DynamicRoutingDataSource dynamicRoutingDataSource = (DynamicRoutingDataSource) ApplicationContextUtils.getBean(DynamicRoutingDataSource.class);
        Connection connection =null;
        try {
            connection = dynamicRoutingDataSource.getConnection();
            //DatabaseMetaData metaData = connection.getMetaData();
            String dbname = connection.getCatalog();//metaData.getCatalogs();// connection.getCatalog();
            //检查改模型是否需要权限
            Object user = CurrentUserHolder.getCurrentUser();
            if(isAuth && user==null)
                throw new BussinessException("当前用户未登录");
            if(isAuth){
                FieldRoleAuthority authority = SSOUtils.userRoleColumns(user.toString(),dbname,tableName);
                if(authority!=null && authority.isAuth())
                {
                    List<ColumnRoleList> columnRoleLists = authority.getFields();
                    if(columnRoleLists==null ||columnRoleLists.size()==0)
                        throw new BussinessException("当前你无权限操作该业务,前联系管理员赋予权限");
                    List<String> fields = columnRoleLists.stream().map(c->c.getColumnName()).collect(Collectors.toList());
                    return fields;
                }
            }
            List<String> getColumns = getColumnArrayByCache(dbname,tableName);
            if(getColumns!=null && getColumns.size()>0)
                return getColumns;
            DbHandler dbHandler = DbUtil.getDbHandler();
            List<Map<String,Object>> columnsMap = dbHandler.getColumns(connection,tableName);
            columnsMap.forEach(item->{
                if(item.containsKey("columnName") && item.get("columnName")!=null)
                    columns.add(item.get("columnName").toString());
            });
            //写入到redis
            GlobalMainConfig globalMainConfig = (GlobalMainConfig) ApplicationContextUtils.getBean(GlobalMainConfig.class);
            String mark = globalMainConfig.getGlobalMainProjectName();
            if(!StringUtil.isNoneEmpty(mark))
                mark = "";
            else mark=mark+":";
            RedisClientService redisClientService = (RedisClientService) ApplicationContextUtils.getBean(RedisClientService.class);
            redisClientService.hashPut(mark+SqlString.DYN_PREFIX+dbname,tableName, JSON.toJSONString(columns));
        } catch (SQLException e) {
            throw new BussinessException("数据连接失败|或数据处理失败 "+e.getMessage());
        }finally {
            if(connection!=null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return columns;
    }
    public static List<String> getColumnArrayByCache(String dsName,String table){
        RedisClientService redisClientService = (RedisClientService) ApplicationContextUtils.getBean(RedisClientService.class);
        GlobalMainConfig globalMainConfig = (GlobalMainConfig) ApplicationContextUtils.getBean(GlobalMainConfig.class);
        String mark = globalMainConfig.getGlobalMainProjectName();
        if(!StringUtil.isNoneEmpty(mark))
            mark = "";
        else mark=mark+":";
        Object col = redisClientService.hashGet(mark+SqlString.DYN_PREFIX+dsName,table);
        if(col==null || !StringUtil.isNoneEmpty(col.toString()))
            return new ArrayList<>();
        List<String> res = JSON.parseObject(col.toString(),new TypeReference<List<String>>(){});
        return res;
    }

    /**
     * 若ID已经存在不会覆盖
     * @param map
     */
    public static void initCreateMap(BaseFields baseFields,Object id, Map<String,Object> map){
        if(null == baseFields)
            baseFields = new BaseFields();
        if(StringUtil.isNoneEmpty(baseFields.getIdField())){
            if(!map.containsKey(baseFields.getIdField()) || map.get(baseFields.getIdField())==null || !StringUtil.isNoneEmpty(map.get(baseFields.getIdField()).toString()))
                map.put(baseFields.getIdField(),id==null?BaseUtil.getUUID():id);
        }
        if(StringUtil.isNoneEmpty(baseFields.getCreateTimeField()))
            map.put(baseFields.getCreateTimeField(),new Date());
        Object user = CurrentUserHolder.getCurrentUser();
        if(StringUtil.isNoneEmpty(baseFields.getCreateUserField()))
            map.put(baseFields.getCreateUserField(),user);
    }

    /**9
     * 会覆盖ID
     * @param map
     */
    public static void initMap(BaseFields baseFields,Object id,Map<String,Object> map){
        if(null == baseFields)
            baseFields = new BaseFields();
        if(StringUtil.isNoneEmpty(baseFields.getIdField()) && !MapUtils.hasValueByStringKey(map,baseFields.getIdField()))
            map.put(baseFields.getIdField(),id==null?BaseUtil.getUUID():id);
        if(StringUtil.isNoneEmpty(baseFields.getCreateTimeField()))
            map.put(baseFields.getCreateTimeField(),new Date());
        Object user = CurrentUserHolder.getCurrentUser();
        if(StringUtil.isNoneEmpty(baseFields.getCreateUserField()))
            map.put(baseFields.getCreateUserField(),user);
    }
    public static void initUpdateMap(BaseFields baseFields,Map<String,Object> map){
        if(null == baseFields)
            baseFields = new BaseFields();
        if(StringUtil.isNoneEmpty(baseFields.getLastModifyTimeField()))
            map.put(baseFields.getLastModifyTimeField(),new Date());
        Object user = CurrentUserHolder.getCurrentUser();
        if(StringUtil.isNoneEmpty(baseFields.getLastModifyUserField()))
            map.put(baseFields.getLastModifyUserField(),user);
    }

    public static boolean fieldExist(Map map,String key){
        if(map!=null && map.containsKey(key))
            return true;
        return false;
    }

    public static boolean fieldIsNotNull(Map map,String key){
        if(map!=null && map.containsKey(key))
        {
            Object v = map.get(key);
            if(v==null)
                return false;
            if(v instanceof String && !StringUtil.isNoneEmpty(v.toString()))
                return false;
            return true;
        }
        return false;
    }
}
