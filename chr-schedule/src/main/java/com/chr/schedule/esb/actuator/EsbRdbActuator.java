package com.chr.schedule.esb.actuator;

import com.alibaba.druid.pool.DruidDataSource;
import com.chr.base.BaseUtil;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.ParamsUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.ESBException;
import com.chr.common.result.Result;
import com.chr.jdbc.DbHandler;
import com.chr.jdbc.DbUtil;
import com.chr.jdbc.InitConnection;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.chr.schedule.esb.EsbDataSource;
import com.chr.schedule.esb.EsbTask;
import com.chr.schedule.esb.utils.EsbMapperUtils;
import com.google.common.collect.Lists;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/**
 * @description: mysql，oracle，sqlserver  //conf:{db_info:[{key:"",sql:"",type:'W/R',params:{},el:true,variables:{},batch:'',batchArr:''}],tran:false}
 * @className EsbRdbActuator
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/9 11:09
 */
public class EsbRdbActuator implements EsbActuator {
    //获取配置的数据源
    @Override
    public Object processor(EsbTask task, Map<String, Object> conf, Map<String, Object> data) throws Exception {
        if(conf==null)
            return Result.ok(false);
        if(!conf.containsKey("db_info") ||conf.get("db_info") ==null ||!(conf.get("db_info") instanceof List) )
            return Result.ok(false);
        boolean tran = false;
        if(conf.containsKey("tran")&&conf.get("tran")!=null && conf.get("tran") instanceof Boolean)
            tran = (boolean) conf.get("tran");
        //增加一个总开关
        Object enable = conf.containsKey("enable")?conf.get("enable"):true;
        if(enable !=null && enable instanceof Boolean){
            Boolean e = (Boolean) enable;
            if(!e) return Result.ok(true);
        }
        else if(enable !=null && enable instanceof String){
            if(ParamsUtils.isRefArg((String) enable,null)){

                enable = EsbMapperUtils.getValue(data, ParamsUtils.getArgStr((String) enable,null),false);
                if(enable==null)
                {
                    return Result.ok(true);
                }
                if(enable != null &&  enable instanceof Boolean && !((Boolean) enable)){
                    return Result.ok(true);
                }
            }
            if(enable != null &&enable instanceof String){
                Boolean e = Boolean.valueOf((String) enable);
                if(!e) return Result.ok(true);
            }
        }

        List<Map<String,Object>> db_info = (List<Map<String, Object>>) conf.get("db_info");
        //判断参数，参数是否需要走spel
        if(db_info.size()==0)
            return Result.ok(false);
        String key = conf.containsKey("key")? (String) conf.get("key") :"0";
        DynamicRoutingDataSource dynamicRoutingDataSource = (DynamicRoutingDataSource) ApplicationContextUtils.getBean(DynamicRoutingDataSource.class);
        DataSource dataSource = (DynamicRoutingDataSource) ApplicationContextUtils.getBean(DataSource.class);
        if(task!=null)
        {
            // 获取数据源
            EsbDataSource esbDataSource = task.getDs();
            if(esbDataSource==null)
                new ESBException("没有配置具体的数据源信息");
            Connection connection = null;
            //判断是走原生JDBC连接还是直接走连接池
            if(!esbDataSource.isPool()){
                if(!StringUtil.isNoneEmpty(esbDataSource.getDriver())||!StringUtil.isNoneEmpty(esbDataSource.getUrl())||!StringUtil.isNoneEmpty(esbDataSource.getUser())||!StringUtil.isNoneEmpty(esbDataSource.getPassword()))
                    throw new ESBException("没有配置具体的数据源信息");
                connection =  InitConnection.getConnection(esbDataSource.getDriver(),esbDataSource.getUrl(),esbDataSource.getUser(),esbDataSource.getPassword());

            }else{
                DruidDataSource druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getResolvedDataSources().get(esbDataSource.getPoolKey());
                if(druidDataSource==null || druidDataSource.isClosed()){
                    druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getExtDataSource().get(esbDataSource.getPoolKey());
                }
                if(druidDataSource==null){
                    throw  new ESBException("指定的连接池无效，请检查");
                }
                try {
                    connection=druidDataSource.getConnection();
                } catch (SQLException throwables) {
                    throw new ESBException("指定的连接池无效，请检查,可能是连接已经失效"+throwables.getMessage());
                }
            }
            //获取到执行的MAP
            Map<String,Object> _map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX+task.getId());
            if(_map==null)
                data.put(GLOBAL_TASK_PREFIX+task.getId(),new LinkedHashMap<>());
            _map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX+task.getId());
            DbHandler dbHandler =  DbUtil.getDbHandler();
            //获取dbsql

            try {

                if(tran)
                    connection.setAutoCommit(false);
                int i =0;
                for (Map<String,Object> db_map :db_info){
                    i++;
                    String index = db_map.containsKey("key")? (String) db_map.get("key") :""+i;
                    //获取是否批量
                    boolean isBatch = false;
                    //获取sqel
                    boolean isEl = false;
                    String sql = "";
                    String type = "";
                    if(db_map.containsKey("batch")&&db_map.get("batch")!=null && db_map.get("batch") instanceof Boolean)
                        isBatch = (boolean) db_map.get("batch");
                    if(db_map.containsKey("el")&&db_map.get("el")!=null && db_map.get("el") instanceof Boolean)
                        isEl = (boolean) db_map.get("el");
                    if(db_map.containsKey("sql")&&db_map.get("sql")!=null && db_map.get("sql") instanceof String)
                        sql = (String) db_map.get("sql");
                    if(db_map.containsKey("type")&&db_map.get("type")!=null && db_map.get("type") instanceof String)
                        type = (String) db_map.get("type");
                    if(!StringUtil.isNoneEmpty(type))
                        type="R";
                    Object params = null;
                    if(db_map.containsKey("params")&&db_map.get("params")!=null)
                        params = db_map.get("params");
                    if(!StringUtil.isNoneEmpty(sql))
                        continue;
                    //获取参数

                    if(isBatch) {
                        //connection.setSavepoint(index+"point");
                        //批量模式下只有插入
                        String useSql = "";
                        //从参数中获取批量的数组，批量模式下只能走sepl
                        List<Map<String, Object>> mapList1 = new ArrayList<>();

                        if (isEl) {
                            ExpressionParser parser = new SpelExpressionParser();
                            EvaluationContext context = new StandardEvaluationContext();
                            Map<String, Object> variables = new LinkedHashMap<>();
                            if (db_map.containsKey("variables") && db_map.get("variables") != null && db_map.get("variables") instanceof Map)
                                variables = (Map<String, Object>) db_map.get("variables");
                            EsbMapperUtils.getMapValue(variables, data, null);
                            variables.forEach((k, v) -> {
                                context.setVariable(k, v);
                            });
                            if (!(params instanceof String))
                                continue;
                            //解析表达式，如果表达式是一个模板表达式，需要为解析传入模板解析器上下文。
                            Expression expression = parser.parseExpression(params.toString(), new TemplateParserContext());
                            mapList1 = (List<Map<String, Object>>) expression.getValue(context);
                        } else {
                            EsbMapperUtils.getMapValue((Map<String, Object>) params,data,null);
                            Object batchArr = null;
                            if (db_map.containsKey("batchArr") && db_map.get("batchArr") != null)
                                batchArr = db_map.get("batchArr");
                            if (!ParamsUtils.isRefArg(batchArr.toString(), null))
                                throw new ESBException("不是引用串");
                            if (!(params instanceof Map))
                                throw new ESBException("params不是json");
                            String arrKey = ParamsUtils.getArgStr(batchArr.toString(), null);

                            Object listObj = EsbMapperUtils.getValue(data, arrKey, null, false);
                            if (listObj == null)
                                throw new ESBException("列表不存在");
                            List<Map<String, Object>> mapList = (List<Map<String, Object>>) listObj;
                            if (mapList.size() == 0)
                                throw new ESBException("列表不能是空");
                            //创建列表参数
                            for (Map<String, Object> field : mapList) {
                                if (params == null) {
                                    mapList1.add(field);
                                    continue;
                                }
                                Map<String, Object> cloneMap = new LinkedHashMap<>();
                                ((Map<String, Object>) params).forEach((k, v) -> {
                                    cloneMap.put(k, v);
                                });

                                EsbMapperUtils.getMapValue(cloneMap, field, null);
                                mapList1.add(cloneMap);
                          }
                        }
                        List<Object []> argList = new ArrayList<>();
                        for (Map<String,Object> map : mapList1){
                            if(!map.containsKey("id")){
                                if(task.getIdType()==2)
                                    map.put("id",BaseUtil.getLongId());
                                else
                                    map.put("id", BaseUtil.getUUID());
                            }
                            if(!map.containsKey("createTime"))
                                map.put("createTime", new Date());
                            Map<String,Object> statementStr = ParamsUtils.analyJoinSql(sql,map);
                            Object _sql = statementStr.get("sql");
                            if(!StringUtil.isNoneEmpty(useSql) && _sql!=null)
                                useSql = _sql.toString();
                            Object ps = (ArrayList<Object>)statementStr.get("params");
                            Object [] objects =null;
                            if(ps!=null)
                                objects = ((ArrayList<Object>)ps).toArray();
                            argList.add(objects);
                        }
                        List<List<Object []>> insertLists = Lists.partition(argList, 100);
                        for (List<Object []>  ll :insertLists){
                            int c= dbHandler.batchUpdate(connection,useSql,ll);
                        }
                        continue;
                    }
                    final Map<String, Object> args = (Map<String, Object>) params;
                    //获取sql
                    EsbMapperUtils.getMapValue((Map<String, Object>) params,data,null);

                    if(isEl){
                        ExpressionParser parser = new SpelExpressionParser();
                        EvaluationContext context = new StandardEvaluationContext();
                        Map<String,Object> variables = new LinkedHashMap<>();
                        if(db_map.containsKey("variables")&&db_map.get("variables")!=null && db_map.get("variables") instanceof Map)
                            variables = (Map<String, Object>) db_map.get("variables");
                        EsbMapperUtils.getMapValue(variables, data, null);
                        variables.forEach((k,v)->{
                            context.setVariable(k,v);
                        });
                        //sqel计算
                        if(args!=null && args instanceof Map){
                            args.forEach((k, v)->{
                                if(v==null)
                                    return;
                                //解析表达式，如果表达式是一个模板表达式，需要为解析传入模板解析器上下文。
                                Expression expression = parser.parseExpression(v.toString(), new TemplateParserContext());
                                if (expression!=null)
                                    args.put(k,expression.getValue(context)) ;
                            });
                        }

                    }else{
                        EsbMapperUtils.getMapValue((Map<String, Object>) params,data,null);
                    }
                    Map<String,Object> statementStr = ParamsUtils.analyJoinSql(sql,args);
                    Object _sql = statementStr.get("sql");
                    Object ps = (ArrayList<Object>)statementStr.get("params");

                    Object [] objects =null;
                    if(ps!=null)
                        objects = ((ArrayList<Object>)ps).toArray();
                    //判断时w 还是r
                    if("r".equals(type.toLowerCase())){
                        //查询

                        List<Map<String,Object>> resultSet = dbHandler.executeQuery(connection,_sql.toString(),objects);
                        _map.put(GLOBAL_TASK_PREFIX + key+"_"+index, resultSet);
                    }
                    else if("w".equals(type.toLowerCase())){
                        int n = dbHandler.update(connection,_sql.toString(),objects);
                        _map.put(GLOBAL_TASK_PREFIX + key+"_"+index,n);
                    }

                }
                if(tran)
                    connection.commit();
            } catch (Exception throwables) {
                try {
                    if(tran)
                       connection.rollback();
                } catch (SQLException e) {
                    throw new ESBException(e.getMessage());
                }
                throw new ESBException(throwables.getMessage());
            }finally {
                try {
                    if(connection!=null){
                        connection.setAutoCommit(true);
                        connection.close();
                    }
                } catch (SQLException throwables) {
                    throw new ESBException(throwables.getMessage());
                }
            }


        }
        return Result.ok(true);
    }
}
