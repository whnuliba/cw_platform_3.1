package com.cw.base.service;

import com.chr.base.BaseMapper;
import com.chr.base.BaseUtil;
import com.chr.cache.RedisClientService;
import com.chr.common.*;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.common.utils.MapUtils;
import com.chr.file.FileHandler;
import com.chr.file.FileInfo;
import com.chr.file.io.BucketItem;
import com.chr.file.io.FileHandlerImpl;
import com.chr.jdbc.DbHandler;
import com.chr.jdbc.DbUtil;
import com.cw.base.config.GlobalMainConfig;
import com.cw.base.eo.*;
import com.cw.base.model.BaseFields;
import com.cw.base.model.ComponentBaseEntity;
import com.cw.base.model.HandleFileDto;
import com.cw.base.utils.MapToObjectUtils;
import com.cw.base.utils.TableUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * @Author: wanghao
 * @Description: BaseComponentServiceiMPL
 * @Date: Create in 9:39 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 *  //DefaultTransactionDefinition definition = new DefaultTransactionDefinition();
 *  //definition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
 * //TransactionStatus transaction = transactionManager.getTransaction(definition);
 * //transactionManager.getDataSource().getConnection()
 * //transactionManager.getDataSource()
 *  //PlatformTransactionManager dataSourceTransactionManager = (PlatformTransactionManager) ApplicationContextUtils.getBean(PlatformTransactionManager.class);
 */
public abstract class BaseComponentServiceImpl<Mapper extends BaseMapper,Model extends ComponentBaseEntity> extends ComponentServiceImpl<Mapper, Model>  implements BaseComponentService<Model> {

    @Value("${global.database.type:MYSQL}")
    private String dbType;

    protected String  tableName(){
        Type superClass = getClass().getGenericSuperclass();
        return  ComponentBaseEntity.getTableName((Class<Model>) ((ParameterizedType) superClass).getActualTypeArguments()[1]);
    }

    protected String  tableComments(){
        Type superClass = getClass().getGenericSuperclass();
        return  TableUtils.getCommentByAnnotation((Class<Model>) ((ParameterizedType) superClass).getActualTypeArguments()[1]);
    }

    protected boolean  tableIsAuth(){
        Type superClass = getClass().getGenericSuperclass();
        return  TableUtils.getAuthByAnnotation((Class<Model>) ((ParameterizedType) superClass).getActualTypeArguments()[1]);
    }

    protected SqlType  sqlType(){
        Type superClass = getClass().getGenericSuperclass();
        return  ComponentBaseEntity.getSqlType((Class<Model>) ((ParameterizedType) superClass).getActualTypeArguments()[1],dbType);
    }
    protected Connection connection()  {
        try {
            return getConnectionStatus().getConnection();
        } catch (SQLException e) {
            LogUtils.getInstance(this.getClass()).error("获取连接失败，可能是没有完成初始化，不影响实际业务操作{}",e);
        }
        return null;
    }

    @Override
    protected BaseFields setBaseField() {
        return new BaseFields();
    }

    @Override
    protected Object getId() {
        return BaseUtil.getUUID();
    }

    public void initCreateMap(BaseFields baseFields, Map<String,Object> map){
        TableUtils.initMap(baseFields,getId(),map);
    }

    @Autowired
    private RedisClientService redisClientService;

    @Autowired
    private GlobalMainConfig globalMainConfig;
    /**9
     * 会覆盖ID
     * @param map
     */
    public void initMap(BaseFields baseFields,Map<String,Object> map){
        TableUtils.initMap(baseFields,getId(),map);
    }
    public void initUpdateMap(BaseFields baseFields,Map<String,Object> map){
        TableUtils.initUpdateMap(baseFields,map);
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createBaseComponent(SqlInsert data) {
        Map<String, Object> baseComp = data.getData();
        if(data.getSqlType()!=null){
            data.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(data.getTableName())? data.getTableName() : tableName();
        boolean isAuth = data.isAuth()?data.isAuth():tableIsAuth();
        List<String> columns =  TableUtils.getColumns(tableName,isAuth);
        if(columns.size()==0)
            throw new BussinessException("字段不存在");
        initCreateMap(setBaseField(),baseComp);
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();//connection();
            SqlBound sqlBound = new SqlBound(tableName,columns,baseComp,data.getSqlType(), SqlExecuteType.INSERT);
            Result rs = createBefore(getConnectionStatus().getConnection(),sqlBound);
            if(!rs.isSuccess())
                throw new BussinessException(rs.getMessage());
            SqlExecutor.executeInsert(getConnectionStatus().getConnection(),sqlBound);
            rs = createAfter(getConnectionStatus().getConnection());
            if(!rs.isSuccess())
                throw new BussinessException(rs.getMessage());
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createBaseComponent(SqlInsert data, BiFunction<Connection,SqlBound,Result> before, Function<Connection,Result> after) {
        Map<String, Object> baseComp = data.getData();
        if(data.getSqlType()!=null){
            data.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(data.getTableName())? data.getTableName() : tableName();
        boolean isAuth = data.isAuth()?data.isAuth():tableIsAuth();
        List<String> columns =  TableUtils.getColumns(tableName,isAuth);
        if(columns.size()==0)
            throw new BussinessException("字段不存在");
        initCreateMap(setBaseField(),baseComp);
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();//connection();
            SqlBound sqlBound = new SqlBound(tableName,columns,baseComp, data.getSqlType(), SqlExecuteType.INSERT);
            Result rs = Result.ok(true);
            if(before!=null){
                rs = before.apply(getConnectionStatus().getConnection(),sqlBound);
                if(!rs.isSuccess())
                    throw new BussinessException(rs.getMessage());
            }
            SqlExecutor.executeInsert(getConnectionStatus().getConnection(),sqlBound);
            if(after!=null){
                rs = after.apply(getConnectionStatus().getConnection());
                if(!rs.isSuccess())
                    throw new BussinessException(rs.getMessage());
            }
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createBaseComponents(SqlInserts data) {
        //获取字段
        //找出需要更新的字段
        List<Map<String, Object>> baseComp = data.getData();
        if(data.getSqlType()!=null){
            data.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(data.getTableName())? data.getTableName() : tableName();
        boolean isAuth = data.isAuth()?data.isAuth():tableIsAuth();
        List<String> columns =  TableUtils.getColumns(tableName,isAuth);
        if(columns.size()==0)
            throw new BussinessException("字段不存在");
        baseComp.forEach(c->initCreateMap(setBaseField(),c));
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,columns,baseComp, data.getSqlType(), SqlExecuteType.INSERT,null);
            Result rs = createsBefore(getConnectionStatus().getConnection(),sqlBound);
            if(!rs.isSuccess())
                throw new BussinessException(rs.getMessage());
            SqlExecutor.executeBatchInsert(getConnectionStatus().getConnection(),sqlBound);
            rs = createsAfter(getConnectionStatus().getConnection());
            if(!rs.isSuccess())
                throw new BussinessException(rs.getMessage());
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createBaseComponents(SqlInserts data, BiFunction<Connection, SqlBound, Result> before, Function<Connection, Result> after) {
        List<Map<String, Object>> baseComp = data.getData();
        if(data.getSqlType()!=null){
            data.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(data.getTableName())? data.getTableName() : tableName();
        boolean isAuth = data.isAuth()?data.isAuth():tableIsAuth();
        List<String> columns =  TableUtils.getColumns(tableName,isAuth);
        if(columns.size()==0)
            throw new BussinessException("字段不存在");
        baseComp.forEach(c->initCreateMap(setBaseField(),c));
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,columns,baseComp, SqlType.MYSQL, SqlExecuteType.INSERT,null);
            Result rs = Result.ok(true);
            if(before!=null){
                rs = before.apply(getConnectionStatus().getConnection(),sqlBound);
                if(!rs.isSuccess())
                    throw new BussinessException(rs.getMessage());
            }
            SqlExecutor.executeBatchInsert(getConnectionStatus().getConnection(),sqlBound);
            if(after!=null){
                rs = after.apply(getConnectionStatus().getConnection());
                if(!rs.isSuccess())
                    throw new BussinessException(rs.getMessage());
            }
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateById(Map<String, Object> baseComp) {
        String tableName = tableName();
        if(!baseComp.containsKey("ID") && !baseComp.containsKey("id"))
            throw new BussinessException("ID不存在");
        initUpdateMap(setBaseField(),baseComp);
        boolean isAuth = tableIsAuth();
        List<String> columns =  TableUtils.getColumns(tableName,isAuth);
        if(columns.size()==0)
            throw new BussinessException("字段不存在");
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,columns,baseComp, SqlType.MYSQL, SqlExecuteType.INSERT);
            //构造WHERE
            List<SqlWhere> sqlWheres = new ArrayList<>();
            SqlWhere sqlWhere = new SqlWhere();
            sqlWhere.setColumn("ID");
            sqlWhere.setCondition(SqlCondition.EQ);
            sqlWhere.setValue(baseComp.get("ID"));
            sqlWheres.add(sqlWhere);
            sqlBound.setSqlWhere(sqlWheres);
            SqlExecutor.executeUpdate(getConnectionStatus().getConnection(),sqlBound);
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteById(String id) {
        String tableName = tableName();
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,null,null, SqlType.MYSQL, SqlExecuteType.INSERT);
            //构造WHERE
            List<SqlWhere> sqlWheres = new ArrayList<>();
            SqlWhere sqlWhere = new SqlWhere();
            sqlWhere.setColumn("ID");
            sqlWhere.setCondition(SqlCondition.EQ);
            sqlWhere.setValue(id);
            sqlWheres.add(sqlWhere);
            sqlBound.setSqlWhere(sqlWheres);
            SqlExecutor.executeDelete(getConnectionStatus().getConnection(),sqlBound);
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }
    @Override
    public Result queryPage(Page<SqlQuery> data) {
        SqlQuery sqlQuery = data.getRequestData();
        if(sqlQuery.getSqlType()==null){
            sqlQuery.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(sqlQuery.getTableName())?sqlQuery.getTableName():tableName();
        if(sqlQuery.getColumns()==null || sqlQuery.getColumns().size()==0){
            boolean isAuth = sqlQuery.isAuth()?sqlQuery.isAuth():tableIsAuth();
            List<String> columns =  TableUtils.getColumns(tableName,isAuth);
            if(columns.size()==0)
                throw new BussinessException("字段不存在");
            sqlQuery.setColumns(columns);
        }
        Connection connection = null;
        try {
            connection =getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,sqlQuery.getColumns(),null, sqlQuery.getSqlType(), SqlExecuteType.INSERT);
            //构造WHERE
            if(sqlQuery.getSqlWhere()!=null && sqlQuery.getSqlWhere().size()>0){
                List<SqlWhere> list = new ArrayList<>();
                sqlQuery.getSqlWhere().forEach(c->{
                    if(StringUtil.isNoneEmpty(c.getColumn()))
                    {
                        if(!StringUtil.isNoneEmpty(c.getCondition()))
                            c.setCondition(SqlCondition.EQ);
                        list.add(c);
                    }
                });
                sqlBound.setSqlWhere(list);
            }
            if(SqlType.MSSQL.name().equals(dbType) && !StringUtil.isNoneEmpty(sqlQuery.getOrderBy())){
                sqlQuery.setOrderBy("ORDER BY CREATE_TIME ASC");
            }
            sqlBound.setOrderBy(sqlQuery.getOrderBy());
            sqlBound.setPredicate(sqlQuery.getPredicate());
            List<Map<String,Object>> res =SqlExecutor.executePageQuery(getConnectionStatus().getConnection(),sqlBound,data.getCurrent()*data.getPageSize(),data.getPageSize());
            int count = SqlExecutor.executePageCountQuery(getConnectionStatus().getConnection(),sqlBound);
            Page<Map<String,Object>> page = new Page<>();
            page.setData(res);
            page.setTotal(count);
            page.setCurrent(data.getCurrent());
            page.setPageSize(data.getPageSize());
            return  Result.ok(page);
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        finally {
            close();
        }
    }

    @Override
    public Result query(SqlQuery sqlQuery) {
        if(sqlQuery.getSqlType()==null){
            sqlQuery.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(sqlQuery.getTableName())?sqlQuery.getTableName():tableName();
        if(sqlQuery.getColumns()==null || sqlQuery.getColumns().size()==0){
            boolean isAuth = sqlQuery.isAuth()?sqlQuery.isAuth():tableIsAuth();
            List<String> columns =  TableUtils.getColumns(tableName,isAuth);
            if(columns.size()==0)
                throw new BussinessException("字段不存在");
            sqlQuery.setColumns(columns);
        }
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,sqlQuery.getColumns(),null, sqlQuery.getSqlType(), SqlExecuteType.INSERT);
            //构造WHERE
            if(sqlQuery.getSqlWhere()!=null && sqlQuery.getSqlWhere().size()>0){
                List<SqlWhere> list = new ArrayList<>();
                sqlQuery.getSqlWhere().forEach(c->{
                    if(StringUtil.isNoneEmpty(c.getColumn()))
                    {
                        if(!StringUtil.isNoneEmpty(c.getCondition()))
                            c.setCondition(SqlCondition.EQ);
                        list.add(c);
                    }
                });
                sqlBound.setSqlWhere(list);
            }
            sqlBound.setOrderBy(sqlQuery.getOrderBy());
            sqlBound.setPredicate(sqlQuery.getPredicate());
            Result rs = queryBefore(getConnectionStatus().getConnection(),sqlBound);
            if(!rs.isSuccess())
                throw new BussinessException(rs.getMessage());
            List<Map<String,Object>> res =SqlExecutor.executeQuery(getConnectionStatus().getConnection(),sqlBound);
            rs = queryAfter(getConnectionStatus().getConnection(),res);
            if(!rs.isSuccess())
                throw new BussinessException(rs.getMessage());
            return  Result.ok(res);
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        finally {
            close();
        }
    }

    @Override
    public Result query(SqlQuery sqlQuery, BiFunction<Connection, SqlBound, Result> before, BiFunction<Connection, List<Map<String, Object>>, Result> after) {
        if(sqlQuery.getSqlType()==null){
            sqlQuery.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(sqlQuery.getTableName())?sqlQuery.getTableName():tableName();
        if(sqlQuery.getColumns()==null || sqlQuery.getColumns().size()==0){
            boolean isAuth = sqlQuery.isAuth()?sqlQuery.isAuth():tableIsAuth();
            List<String> columns =  TableUtils.getColumns(tableName,isAuth);
            if(columns.size()==0)
                throw new BussinessException("字段不存在");
            sqlQuery.setColumns(columns);
        }
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,sqlQuery.getColumns(),null, sqlQuery.getSqlType(), SqlExecuteType.INSERT);
            if(sqlQuery.getSqlWhere()!=null && sqlQuery.getSqlWhere().size()>0){
                List<SqlWhere> list = new ArrayList<>();
                sqlQuery.getSqlWhere().forEach(c->{
                    if(StringUtil.isNoneEmpty(c.getColumn()))
                    {
                        if(!StringUtil.isNoneEmpty(c.getCondition()))
                            c.setCondition(SqlCondition.EQ);
                        list.add(c);
                    }
                });
                sqlBound.setSqlWhere(list);
            }
            sqlBound.setOrderBy(sqlQuery.getOrderBy());
            sqlBound.setPredicate(sqlQuery.getPredicate());
            Result rs = Result.ok(true);
            if(before!=null){
                rs = before.apply(getConnectionStatus().getConnection(),sqlBound);
                if(!rs.isSuccess())
                    throw new BussinessException(rs.getMessage());
            }
            List<Map<String,Object>> res =SqlExecutor.executeQuery(getConnectionStatus().getConnection(),sqlBound);
            if(after!=null){
                rs = after.apply(getConnectionStatus().getConnection(),res);
                if(!rs.isSuccess())
                    throw new BussinessException(rs.getMessage());
            }
            return  Result.ok(res);
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        finally {
            close();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result delete(SqlQuery sqlQuery) {
        if(sqlQuery.getSqlType()==null){
            sqlQuery.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(sqlQuery.getTableName())?sqlQuery.getTableName():tableName();
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,null,null, sqlQuery.getSqlType(), SqlExecuteType.INSERT);
            //构造WHERE
            List<SqlWhere> sqlWheres = new ArrayList<>();
            if(sqlQuery.getSqlWhere()!=null && sqlQuery.getSqlWhere().size()>0){
                sqlQuery.getSqlWhere().forEach(c->{
                    if(StringUtil.isNoneEmpty(c.getColumn()))
                    {
                        if(!StringUtil.isNoneEmpty(c.getCondition()))
                            c.setCondition(SqlCondition.EQ);
                        sqlWheres.add(c);
                    }
                });
                sqlBound.setSqlWhere(sqlWheres);
            }
            sqlBound.setPredicate(sqlQuery.getPredicate());

            Result rs = deleteBefore(getConnectionStatus().getConnection(),sqlBound);
            if(!rs.isSuccess())
                throw new BussinessException(rs.getMessage());
            SqlExecutor.executeDelete(getConnectionStatus().getConnection(),sqlBound);
            rs = deleteAfter(getConnectionStatus().getConnection());
            if(!rs.isSuccess())
                throw new BussinessException(rs.getMessage());
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result delete(SqlQuery sqlQuery, BiFunction<Connection, SqlBound, Result> before, Function<Connection, Result> after) {
        if(sqlQuery.getSqlType()==null){
            sqlQuery.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(sqlQuery.getTableName())?sqlQuery.getTableName():tableName();
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,null,null,sqlQuery.getSqlType(), SqlExecuteType.INSERT);
            //构造WHERE
            List<SqlWhere> sqlWheres = new ArrayList<>();
            if(sqlQuery.getSqlWhere()!=null && sqlQuery.getSqlWhere().size()>0){
                sqlQuery.getSqlWhere().forEach(c->{
                    if(StringUtil.isNoneEmpty(c.getColumn()))
                    {
                        if(!StringUtil.isNoneEmpty(c.getCondition()))
                            c.setCondition(SqlCondition.EQ);
                        sqlWheres.add(c);
                    }
                });
                sqlBound.setSqlWhere(sqlWheres);
            }
            sqlBound.setPredicate(sqlQuery.getPredicate());

            Result rs = Result.ok(true);
            if(before!=null){
                rs = before.apply(getConnectionStatus().getConnection(),sqlBound);
                if(!rs.isSuccess())
                    throw new BussinessException(rs.getMessage());
            }
            SqlExecutor.executeDelete(getConnectionStatus().getConnection(),sqlBound);
            if(after!=null){
                rs = after.apply(getConnectionStatus().getConnection());
                if(!rs.isSuccess())
                    throw new BussinessException(rs.getMessage());
            }
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result update(SqlQuery sqlQuery) {
        if(sqlQuery.getSqlType()==null){
            sqlQuery.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(sqlQuery.getTableName())?sqlQuery.getTableName():tableName();
        boolean isAuth = sqlQuery.isAuth()?sqlQuery.isAuth():tableIsAuth();
        List<String> columns =  TableUtils.getColumns(tableName,isAuth);
        if(columns.size()==0)
            throw new BussinessException("字段不存在");
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,columns,sqlQuery.getParameterMap(), sqlQuery.getSqlType(), SqlExecuteType.INSERT);
            List<SqlWhere> sqlWheres = new ArrayList<>();
            if(sqlQuery.getSqlWhere()!=null && sqlQuery.getSqlWhere().size()>0){
                sqlQuery.getSqlWhere().forEach(c->{
                    if(StringUtil.isNoneEmpty(c.getColumn()))
                    {
                        if(!StringUtil.isNoneEmpty(c.getCondition()))
                            c.setCondition(SqlCondition.EQ);
                        sqlWheres.add(c);
                    }
                });
                sqlBound.setSqlWhere(sqlWheres);
            }
            sqlBound.setPredicate(sqlQuery.getPredicate());

            Result rs = updateBefore(getConnectionStatus().getConnection(),sqlBound);
            if(!rs.isSuccess())
                throw new BussinessException(rs.getMessage());
            SqlExecutor.executeUpdate(getConnectionStatus().getConnection(),sqlBound);
            rs = updateAfter(getConnectionStatus().getConnection());
            if(!rs.isSuccess())
                throw new BussinessException(rs.getMessage());
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result update(SqlQuery sqlQuery, BiFunction<Connection, SqlBound, Result> before, Function<Connection, Result> after) {
        if(sqlQuery.getSqlType()==null){
            sqlQuery.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(sqlQuery.getTableName())?sqlQuery.getTableName():tableName();
        boolean isAuth = sqlQuery.isAuth()?sqlQuery.isAuth():tableIsAuth();
        List<String> columns =  TableUtils.getColumns(tableName,isAuth);
        if(columns.size()==0)
            throw new BussinessException("字段不存在");
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,columns,sqlQuery.getParameterMap(), sqlQuery.getSqlType(), SqlExecuteType.INSERT);
            List<SqlWhere> sqlWheres = new ArrayList<>();
            if(sqlQuery.getSqlWhere()!=null && sqlQuery.getSqlWhere().size()>0){
                sqlQuery.getSqlWhere().forEach(c->{
                    if(StringUtil.isNoneEmpty(c.getColumn()))
                    {
                        if(!StringUtil.isNoneEmpty(c.getCondition()))
                            c.setCondition(SqlCondition.EQ);
                        sqlWheres.add(c);
                    }
                });
                sqlBound.setSqlWhere(sqlWheres);
            }
            sqlBound.setPredicate(sqlQuery.getPredicate());

            Result rs = Result.ok(true);
            if(before!=null){
                rs = before.apply(getConnectionStatus().getConnection(),sqlBound);
                if(!rs.isSuccess())
                    throw new BussinessException(rs.getMessage());
            }
            SqlExecutor.executeUpdate(getConnectionStatus().getConnection(),sqlBound);
            if(after!=null){
                rs = after.apply(getConnectionStatus().getConnection());
                if(!rs.isSuccess())
                    throw new BussinessException(rs.getMessage());
            }
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    public Result queryById(String id) {
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.addWhere("ID", SqlCondition.EQ,id);
        return query(sqlQuery);
    }

    @Override
    public Result createBefore(Connection connection, SqlBound data) {
        return Result.ok(true);
    }

    @Override
    public Result createsBefore(Connection connection, SqlBound data) {
        return  Result.ok(true);
    }

    @Override
    public Result queryBefore(Connection connection, SqlBound data) {
        return  Result.ok(true);
    }

    @Override
    public Result deleteBefore(Connection connection, SqlBound data) {
        return  Result.ok(true);
    }

    @Override
    public Result updateBefore(Connection connection, SqlBound data) {
        return  Result.ok(true);
    }

    @Override
    public Result createAfter(Connection connection) {
        return  Result.ok(true);
    }

    @Override
    public Result createsAfter(Connection connection) {
        return  Result.ok(true);
    }

    @Override
    public Result queryAfter(Connection connection, List<Map<String, Object>> data) {
        return  Result.ok(true);
    }

    @Override
    public Result deleteAfter(Connection connection) {
        return  Result.ok(true);
    }

    @Override
    public Result updateAfter(Connection connection) {
        return  Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result extendUpdate(String mode,String key,Map<String, Object> params) {
        String mark = globalMainConfig.getGlobalMainProjectName();
        if(!StringUtil.isNoneEmpty(mark))
            mark = SqlString.MAPPER_PREFIX;
        else mark=mark+":"+SqlString.MAPPER_PREFIX;
        Object sqlObj = redisClientService.hashGet(mark+mode,key);
        Assert.notEmpty(sqlObj,"没有对应的模型映射关系");
        Map<String,Object> statementStr = null;
        Connection connection = null;
        int n = 0;
        try {
            connection = getConnectionStatus().getConnection();
            statementStr = ParamsUtils.analyJoinSql(sqlObj.toString(),params);
            Object sql = statementStr.get("sql");
            Object ps = (ArrayList<Object>)statementStr.get("params");

            Object [] objects =null;
            if(ps!=null)
                objects = ((ArrayList<Object>)ps).toArray();
            DbHandler dbHandler = DbUtil.getDbHandler();
            n = dbHandler.update(getConnectionStatus().getConnection(),sql.toString(),objects);
        } catch (IOException e) {
            throw new BussinessException("解析执行SQL报错"+e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return Result.ok(n);
    }

    @Override
    public Result extendQuery(String mode,String key,Map<String, Object> params) {

        String mark = globalMainConfig.getGlobalMainProjectName();
        if(!StringUtil.isNoneEmpty(mark))
            mark = SqlString.MAPPER_PREFIX;
        else mark=mark+":"+SqlString.MAPPER_PREFIX;

        Object sqlObj = redisClientService.hashGet(mark+mode,key);
        Assert.notEmpty(sqlObj,"没有对应的模型映射关系");
        Map<String,Object> statementStr = null;
        Connection connection = null;
        int n = 0;
        List<Map<String,Object>> resultSet = null;
        try {
            connection = getConnectionStatus().getConnection();
            statementStr = ParamsUtils.analyJoinSql(sqlObj.toString(),params);
            Object sql = statementStr.get("sql");
            Object ps = (ArrayList<Object>)statementStr.get("params");

            Object [] objects =null;
            if(ps!=null)
                objects = ((ArrayList<Object>)ps).toArray();
            DbHandler dbHandler = DbUtil.getDbHandler();
            resultSet = dbHandler.executeQuery(getConnectionStatus().getConnection(),sql.toString(),objects);
        } catch (IOException e) {
            throw new BussinessException("解析执行SQL报错1"+e.getMessage());
        } catch (Exception e) {
            throw new BussinessException("解析执行SQL报错2"+e.getMessage());
        } finally {
            close();
        }
        return Result.ok(resultSet);
    }

    @Override
    public Result deleteFile(Map<String,Object> map,Model model) {
        return null;
    }

    /**
     * 处理3个必要字段 ROW_RECORD/FIELD/ROW_INDEX_ONLY
     * @param map
     * @param model
     * @param files
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result fileUpload(Map<String,Object> map,Model model, MultipartFile[] files) {
        if(map==null)
            throw new BussinessException("数据参数不能为空");
        //处理3个必要字段 ROW_RECORD/FIELD
        String filename = "";
        String folder_1 = "";
        if(!MapUtils.hasValueByStringKey(map,"ROW_RECORD"))
            throw new BussinessException("默认方法下必须存在指定行记录标识，也可以是ID");
        if(!MapUtils.hasValueByStringKey(map,"FIELD"))
            throw new BussinessException("默认方法下必须存在指定属性标识，也可以是字段名称");
        if(!MapUtils.hasValueByStringKey(map,"ROW_INDEX_ONLY"))
            throw new BussinessException("默认方法下必须存在指定行唯一标识，用于找到唯一记录，也可以是字段名称ID");
        String ROW_RECORD = map.get("ROW_RECORD").toString(); //默认是ID
        String FIELD = map.get("FIELD").toString();//主要用与存放文件名 一般是自字段
        String ROW_INDEX_ONLY = map.get("ROW_INDEX_ONLY").toString();
        if(map.containsKey("ROW_RECORD"))
            map.remove("ROW_RECORD");
        if(map.containsKey("FIELD"))
            map.remove("FIELD");
        if(map.containsKey("ROW_INDEX_ONLY"))
            map.remove("ROW_INDEX_ONLY");
        if(!MapUtils.hasValueByStringKey(map,ROW_INDEX_ONLY))
            throw new BussinessException("唯一标识没有指定的值，无法锁定行对象，请检查");

        if(map.containsKey(FIELD) && map.get(FIELD)!=null)
        {
            filename=map.get(FIELD).toString();
        }
        if(MapUtils.hasValueByStringKey(map,ROW_RECORD))
        {
            folder_1=map.get(ROW_RECORD).toString();
        }
        String path = (StringUtil.isNoneEmpty(folder_1)?folder_1+"/"+FIELD:FIELD)+"/";
        try {
            List<String> fns =  new ArrayList<>();//String[files.length];
            SqlQuery sqlQuery = SqlQuery.createQuery().addWhere(ROW_INDEX_ONLY, SqlCondition.EQ,map.get(ROW_INDEX_ONLY));
            List<Map<String,Object>> mapList = (List<Map<String, Object>>) query(sqlQuery).getData();
            if(mapList==null || mapList.size()==0)
                throw new BussinessException("当前供应商项目已经不存在");
            for (MultipartFile file:files){
                fns.add(file.getOriginalFilename());
            }
            List<String> exists = new ArrayList<>();
            if(StringUtil.isNoneEmpty(filename)){
                exists.addAll(Arrays.asList(filename.split(";")));
            }
            for (String fn :fns ){
                if(exists.contains(fn))
                    continue;
                exists.add(fn);
            }
            String aliasName = String.join(";",exists);
            Map<String,Object> objectMap = mapList.get(0);
            objectMap.put(FIELD,aliasName);
            updateById(objectMap);

            FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
            for (MultipartFile file:files){
                FileInfo fileInfo = new FileInfo();
                fileInfo.setContentType(file.getContentType());
                String fullPath = tableComments()+"/"+path+file.getOriginalFilename();
                String newfullPath = tableComments()+"/"+path+"his/"+file.getOriginalFilename();
                fileHandler.minIORename(null,newfullPath,fullPath);
                fileInfo.setFileName(fullPath);
                fileInfo.setFileSize(file.getSize());
                fns.add(file.getOriginalFilename());
                fileHandler.minIOUpload(fileInfo,file.getInputStream());
            }

        }  catch (IOException e) {
            throw new RuntimeException(e);
        }

        return Result.ok();
    }
    @Override
    public Result removeFile(String data) {
        HandleFileDto<Model> handleFileDto = new HandleFileDto<>();
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            Map<String,Object> mapObj = objectMapper.readValue(data,Map.class);
            if(!MapUtils.hasValueByStringKey(mapObj,"fileName")){
                throw new BussinessException("fileName不存在");
            }
            handleFileDto.setFileName(mapObj.get("fileName").toString());
            if(!MapUtils.hasValueByStringKey(mapObj,"details")){
                throw new BussinessException("details不存在");
            }


            Map<String,Object> map = (Map<String, Object>) mapObj.get("details");
            String filename = "";
            String folder_1 = "";
            if(!MapUtils.hasValueByStringKey(map,"ROW_RECORD"))
                throw new BussinessException("默认方法下必须存在指定行记录标识，也可以是ID");
            if(!MapUtils.hasValueByStringKey(map,"FIELD"))
                throw new BussinessException("默认方法下必须存在指定属性标识，也可以是字段名称");
//            if(!MapUtils.hasValueByStringKey(map,"ROW_INDEX_ONLY"))
//                throw new BussinessException("默认方法下必须存在指定行唯一标识，用于找到唯一记录，也可以是字段名称ID");
            String ROW_RECORD = map.get("ROW_RECORD").toString(); //默认是ID
            String FIELD = map.get("FIELD").toString();//主要用与存放文件名 一般是自字段
            String ROW_INDEX_ONLY = map.get("ROW_INDEX_ONLY").toString();
            if(map.containsKey("ROW_RECORD"))
                map.remove("ROW_RECORD");
            if(map.containsKey("FIELD"))
                map.remove("FIELD");
            if(map.containsKey("ROW_INDEX_ONLY"))
                map.remove("ROW_INDEX_ONLY");
            if(!MapUtils.hasValueByStringKey(map,ROW_INDEX_ONLY))
                throw new BussinessException("唯一标识没有指定的值，无法锁定行对象，请检查");

            if(map.containsKey(FIELD) && map.get(FIELD)!=null)
            {
                filename=map.get(FIELD).toString();
            }
            if(MapUtils.hasValueByStringKey(map,ROW_RECORD))
            {
                folder_1=map.get(ROW_RECORD).toString();
            }
            List<String> fileNames = new ArrayList<>();
            //删除文件字段
            if(StringUtil.isNoneEmpty(filename)){
                for(String f : filename.split(";")){
                    if(!f.equals(handleFileDto.getFileName())){
                        fileNames.add(f);
                    }
                }
            }
            if(fileNames.size()>0)
                map.put(FIELD,String.join(";",fileNames));
            else
                map.put(FIELD,"");
            updateById(map);
            String path = (StringUtil.isNoneEmpty(folder_1)?folder_1+"/"+FIELD:FIELD)+"/"+handleFileDto.getFileName();
            FileInfo fileInfo = new FileInfo();
            String fullPath = tableComments()+"/"+path;
            fileInfo.setFileName(fullPath);
            FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
            fileHandler.minIORemoveFile(fileInfo);
            return Result.ok();
        }catch (Exception ex){
            throw new BussinessException(ex.getMessage());
        }
    }

    @Override
    public Result<InputStream> downloadFile(String data, OutputStream outputStream) {
        HandleFileDto<Model> handleFileDto = new HandleFileDto<>();
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            Map<String,Object> mapObj = objectMapper.readValue(data,Map.class);
            if(!MapUtils.hasValueByStringKey(mapObj,"fileName")){
                throw new BussinessException("fileName不存在");
            }
            handleFileDto.setFileName(mapObj.get("fileName").toString());
            if(!MapUtils.hasValueByStringKey(mapObj,"details")){
                throw new BussinessException("details不存在");
            }


            Map<String,Object> map = (Map<String, Object>) mapObj.get("details");
            String filename = "";
            String folder_1 = "";
            if(!MapUtils.hasValueByStringKey(map,"ROW_RECORD"))
                throw new BussinessException("默认方法下必须存在指定行记录标识，也可以是ID");
            if(!MapUtils.hasValueByStringKey(map,"FIELD"))
                throw new BussinessException("默认方法下必须存在指定属性标识，也可以是字段名称");
            if(!MapUtils.hasValueByStringKey(map,"ROW_INDEX_ONLY"))
                throw new BussinessException("默认方法下必须存在指定行唯一标识，用于找到唯一记录，也可以是字段名称ID");
            String ROW_RECORD = map.get("ROW_RECORD").toString(); //默认是ID
            String FIELD = map.get("FIELD").toString();//主要用与存放文件名 一般是自字段
            String ROW_INDEX_ONLY = map.get("ROW_INDEX_ONLY").toString();
            if(map.containsKey("ROW_RECORD"))
                map.remove("ROW_RECORD");
            if(map.containsKey("FIELD"))
                map.remove("FIELD");
            if(map.containsKey("ROW_INDEX_ONLY"))
                map.remove("ROW_INDEX_ONLY");
            if(!MapUtils.hasValueByStringKey(map,ROW_INDEX_ONLY))
                throw new BussinessException("唯一标识没有指定的值，无法锁定行对象，请检查");

            if(map.containsKey(FIELD) && map.get(FIELD)!=null)
            {
                filename=map.get(FIELD).toString();
            }
            if(MapUtils.hasValueByStringKey(map,ROW_RECORD))
            {
                folder_1=map.get(ROW_RECORD).toString();
            }
            String path = (StringUtil.isNoneEmpty(folder_1)?folder_1+"/"+FIELD:FIELD)+"/"+handleFileDto.getFileName();
            FileInfo fileInfo = new FileInfo();
            String fullPath = tableComments()+"/"+path;
            fileInfo.setFileName(fullPath);
            FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
            Result<InputStream> result = fileHandler.minIODownload(fileInfo);
            InputStream inputStream = result.getData();
            try {
                byte[] bytes = new byte[1024];
                int len = 0;
                while ((len=inputStream.read(bytes))>0) {
                    outputStream.write(bytes,0,len);
                }
                outputStream.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }finally {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

        } catch (JsonProcessingException e) {
            throw new BussinessException(e.getMessage());
        }
        return Result.ok();
    }


    @Override
    public Result<List<String>> minIOBuckets() {
        FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
        return fileHandler.minIOBuckets();
    }

    @Override
    public Result<List<BucketItem>> minIOObjects(String bucket, String prefix, boolean recursive,Map<String,String> extraHeaders,Map<String,String> extraQueryParams) {
        FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
        return fileHandler.minIOObjects(bucket,prefix,recursive,extraHeaders,extraQueryParams);
    }

    @Override
    public Model find(SqlQuery query) {
        Result<List<Map<String,Object>>>  result = query(query);
        List<Map<String,Object>> mapList = result.getData();
        if(mapList==null || mapList.size()==0)
            return  null;
        if(mapList.size()>1)
            throw new BussinessException("One record is expected, but the query result is multiple records");
        Map<String,Object> map = mapList.get(0);
        if(map==null && map.size()==0)
            throw new BussinessException("Response result error,Because it could be a data conversion error");
        Type superClass = getClass().getGenericSuperclass();
        Class<Model> clz =  (Class<Model>) ((ParameterizedType) superClass).getActualTypeArguments()[1];
        return MapToObjectUtils.mapper(map,clz);
    }

    @Override
    public List<Model> multiFind(SqlQuery query) {
        Result<List<Map<String,Object>>>  result = query(query);
        List<Map<String,Object>> mapList = result.getData();
        if(mapList==null && mapList.size()==0)
            return  new ArrayList<>();
        Type superClass = getClass().getGenericSuperclass();
        Class<Model> clz =  (Class<Model>) ((ParameterizedType) superClass).getActualTypeArguments()[1];
        return MapToObjectUtils.mapper(mapList,clz);
    }

    @Override
    public List<Model> find(Model query) {
        if(query==null)
            throw new BussinessException("The parameter cannot be null");
        Map<String,Object> map = MapToObjectUtils.objectToUpperCaseMap(query);
        if(map==null && map.size()==0)
            throw new BussinessException("Response result error,Because it could be a data conversion error");
        SqlQuery sqlQuery = new SqlQuery();
        map.forEach((k,v)->{
            sqlQuery.addWhere(k,SqlCondition.EQ,v);
        });
        return multiFind(sqlQuery);
    }

    @Override
    public int count(SqlQuery sqlQuery) {
        if(sqlQuery.getSqlType()==null){
            sqlQuery.setSqlType(sqlType());
        }
        String tableName = StringUtil.isNoneEmpty(sqlQuery.getTableName())?sqlQuery.getTableName():tableName();
        if(sqlQuery.getColumns()==null || sqlQuery.getColumns().size()==0){
            boolean isAuth = sqlQuery.isAuth()?sqlQuery.isAuth():tableIsAuth();
            List<String> columns =  TableUtils.getColumns(tableName,isAuth);
            if(columns.size()==0)
                throw new BussinessException("字段不存在");
            sqlQuery.setColumns(columns);
        }
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,sqlQuery.getColumns(),null, sqlQuery.getSqlType(), SqlExecuteType.INSERT);
            if(sqlQuery.getSqlWhere()!=null && sqlQuery.getSqlWhere().size()>0){
                List<SqlWhere> list = new ArrayList<>();
                sqlQuery.getSqlWhere().forEach(c->{
                    if(StringUtil.isNoneEmpty(c.getColumn()))
                    {
                        if(!StringUtil.isNoneEmpty(c.getCondition()))
                            c.setCondition(SqlCondition.EQ);
                        list.add(c);
                    }
                });
                sqlBound.setSqlWhere(list);
            }
            sqlBound.setOrderBy(sqlQuery.getOrderBy());
            int count =SqlExecutor.executePageCountQuery(getConnectionStatus().getConnection(),sqlBound);
            return count;
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        finally {
            close();
        }
    }

}
