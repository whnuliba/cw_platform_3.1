package com.cw.data.component.service.impl;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseUtil;
import com.chr.cache.RedisClientService;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.jdbc.DbHandler;
import com.chr.jdbc.DbUtil;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.config.GlobalMainConfig;
import com.cw.base.eo.*;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.base.utils.MapToObjectUtils;
import com.cw.data.component.DataConstant;
import com.cw.data.component.mapper.*;
import com.cw.data.component.model.*;
import com.cw.data.component.service.CwDynTableColumnService;
import com.cw.data.component.service.CwDynTableMapperService;
import com.cw.data.component.service.CwDynTableNameService;
import com.cw.data.component.utils.DataComponentUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: wanghao
 * @Description: CwDynTableNameServiceImpl
 * @Date: Create in 12:44 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDynTableNameServiceImpl extends BaseComponentServiceImpl<CwDynTableNameMapper, CwDynTableName> implements CwDynTableNameService {
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Autowired
    private CwDynTableNameMapper cwDynTableNameMapper;
    @Autowired
    private CwDynTableColumnMapper cwDynTableColumnMapper;
    @Autowired
    private CwDynTableDatabaseMapper cwDynTableDatabaseMapper;
    @Autowired
    private CwDynTableDatasourceMapper cwDynTableDatasourceMapper;
    @Autowired
    private CwDynTableColumnService cwDynTableColumnService;

    @Autowired
    private CwDynTableColumnRoleMapper cwDynTableColumnRoleMapper;

    @Autowired
    private RedisClientService redisClientService;

    @Autowired
    private CwDynTableMapperService cwDynTableMapperService;

    @Autowired
    private GlobalMainConfig globalMainConfig;
    @Override
    protected CwDynTableNameMapper mapper() {
        return cwDynTableNameMapper;
    }

    @Override
    protected CwDynTableName defaultModel() {
        return new CwDynTableName();
    }

    @Override
    protected String tableName() {
        return CwDynTableName.getTableName(CwDynTableName.class);
    }

    @Override
    protected Connection connection() {
        try {
            return dynamicRoutingDataSource.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result synchronizationColumn(String ds,String db,String tableName,String comment) {
        //获取配置的数据源 1
        CwDynTableDatasource cwDynTableDatasource =  cwDynTableDatasourceMapper.selectByDsName(ds);
        if(cwDynTableDatasource==null)
            throw new BussinessException("没有配置数据源");

        //通过数据库地址标识获取到数据源
        CwDynTableDatabase cwDynTableDatabase =cwDynTableDatabaseMapper.selectByDsIdAndDbName(cwDynTableDatasource.getId(),db);
        if(cwDynTableDatabase ==null)
            throw new BussinessException("没有配置数据库");
        CwDynTableName cwDynTableName = cwDynTableNameMapper.selectByTableName(cwDynTableDatabase.getId(),tableName);
        List<CwDynTableColumn> cwDynTableColumnList = DataComponentUtils.getColumnByTable(cwDynTableDatasource,tableName);
        List<String> col = cwDynTableColumnList.stream().map(c->c.getColumnName()).collect(Collectors.toList());
        String mark = globalMainConfig.getGlobalMainProjectName();
        if(!StringUtil.isNoneEmpty(mark))
            mark = "";
        else mark=mark+":";
        redisClientService.hashPut(mark+SqlString.DYN_PREFIX+ds,tableName, JSON.toJSONString(col));
        if(cwDynTableName ==null){
            cwDynTableName = new CwDynTableName();
            cwDynTableName.saveInit();
            cwDynTableName.setTableName(tableName);
            cwDynTableName.setDbId(cwDynTableDatabase.getId());
            cwDynTableName.setTableMapper(tableName);
            cwDynTableName.setTableComments(comment);
            cwDynTableName.setId(BaseUtil.getUUID());
            cwDynTableName.setBizCode(cwDynTableDatabase.getDatabaseName()+":"+tableName);
            cwDynTableNameMapper.insert(cwDynTableName);
            //同步字段
            final String tId = cwDynTableName.getId();
            cwDynTableColumnList.forEach(c->c.setTableId(tId));
            cwDynTableColumnMapper.batchInsert(cwDynTableColumnList);
            return Result.ok(true);
        }
        List<CwDynTableColumn> columns = cwDynTableColumnMapper.selectByTabId(cwDynTableName.getId());
        List<String> syncCols = cwDynTableColumnList.stream().map(c->c.getColumnName()).collect(Collectors.toList());
        Map<String,CwDynTableColumn> syncColMap = cwDynTableColumnList.stream().collect(Collectors.toMap(c->c.getColumnName(),k->k,(k1,k2)->k2));
        List<String> dbCols = columns.stream().map(c->c.getColumnName()).collect(Collectors.toList());
        columns.forEach(item->{
            if(!syncCols.contains(item.getColumnName())){
                cwDynTableColumnMapper.deleteByPrimaryKey(item.getId());
                //同事删除属性角色中的所有该字段
                cwDynTableColumnRoleMapper.deleteByColumnId(item.getId());
                return;
            }
            CwDynTableColumn cwDynTableColumn = syncColMap.get(item.getColumnName());
            item.setColumnLength(cwDynTableColumn.getColumnLength());
            item.setColumnType(cwDynTableColumn.getColumnType());
            item.setColumnComments(cwDynTableColumn.getColumnComments());
            item.updateInit();
            cwDynTableColumnMapper.updateByPrimaryKeySelective(item);
            //创建存储与redis的结构
        });

        //判断新增
        List<CwDynTableColumn> addList = new ArrayList<>();
        final String tId = cwDynTableName.getId();
        cwDynTableColumnList.forEach(c->{
            if(!dbCols.contains(c.getColumnName()))
            {
                c.saveInit();
                c.setTableId(tId);
                addList.add(c);
            }
        });
        if(addList.size()>0){
            cwDynTableColumnMapper.batchInsert(addList);
        }
        return Result.ok(true);
    }

    @Override
    public Result synchronizationDbColumn(String ds, String db, String tableName) {
        CwDynTableDatasource cwDynTableDatasource =  cwDynTableDatasourceMapper.selectByDsName(ds);
        if(cwDynTableDatasource==null)
            throw new BussinessException("没有配置数据源");
        DbHandler dbHandler = DbUtil.getDbHandler();
        List<Map<String,String>> lst =  dbHandler.getTables(cwDynTableDatasource.getJdbcDriver(),cwDynTableDatasource.getJdbcUri()
                ,cwDynTableDatasource.getJdbcUsername(),cwDynTableDatasource.getJdbcPassword(),db,db,cwDynTableDatasource.getDsType());
        if(lst==null || lst.isEmpty())
            return Result.ok(true);
        lst.forEach(c->{
            try {
                synchronizationColumn(ds,db,c.get("tableName"),c.get("comment"));
            }catch (Exception ex){
                LogUtils.getInstance(this.getClass()).error("执行失败{}",ex);
            }
        });
        return Result.ok(true);
    }

    @Override
    public Result createViewScript(String projectPath,String ds, String db, String tableName) {
        //获取配置的数据源 1
        CwDynTableDatasource cwDynTableDatasource =  cwDynTableDatasourceMapper.selectByDsName(ds);
        if(cwDynTableDatasource==null)
            throw new BussinessException("没有配置数据源");

        //通过数据库地址标识获取到数据源
        CwDynTableDatabase cwDynTableDatabase =cwDynTableDatabaseMapper.selectByDsIdAndDbName(cwDynTableDatasource.getId(),db);
        if(cwDynTableDatabase ==null)
            throw new BussinessException("没有配置数据库");
        List<CwDynTableName> cwDynTableNames = cwDynTableNameMapper.selectByTableNameByDbId(cwDynTableDatabase.getId());
        /**
         *     deleteUri:'/cw-pms-app/pms_pro_material/deleteById',
         *     editUri:'/cw-pms-app/pms_pro_material/updateById',
         *     addUri:'/cw-pms-app/pms_pro_material/createBaseComponent',
         *     queryUri:'/cw-pms-app/pms_pro_material/queryPage',
         *     batchAddUri:'/cw-pms-app/pms-work-task/batchCreateBaseComponent',
         *     fileUpload:'/cw-pms-app/pms-work-task/uploadFile',
         *     fileDownload:'/cw-pms-app/pms-work-task/downloadFile',
         *     removeFile:'/cw-pms-app/pms-work-task/removeFile',
         */

        cwDynTableNames.forEach(table->{
            String jsonTemp = DataConstant.jsonTableTemplate;
            StringBuilder stringBuilder = new StringBuilder();

            StringBuilder urlBuilder = new StringBuilder();
            urlBuilder.append("       "+"deleteUri:'/"+projectPath+"/"+table.getTableName().toLowerCase().replace("_","-")+"/deleteById',\n");
            urlBuilder.append("       "+"editUri:'/"+projectPath+"/"+table.getTableName().toLowerCase().replace("_","-")+"/updateById',\n");
            urlBuilder.append("       "+"addUri:'/"+projectPath+"/"+table.getTableName().toLowerCase().replace("_","-")+"/createBaseComponent',\n");
            urlBuilder.append("       "+"queryUri:'/"+projectPath+"/"+table.getTableName().toLowerCase().replace("_","-")+"/queryPage',\n");
            urlBuilder.append("       "+"batchAddUri:'/"+projectPath+"/"+table.getTableName().toLowerCase().replace("_","-")+"/batchCreateBaseComponent',\n");
            urlBuilder.append("       "+"fileUpload:'/"+projectPath+"/"+table.getTableName().toLowerCase().replace("_","-")+"/uploadFile',\n");
            urlBuilder.append("       "+"fileDownload:'/"+projectPath+"/"+table.getTableName().toLowerCase().replace("_","-")+"/downloadFile',\n");
            urlBuilder.append("       "+"removeFile:'/"+projectPath+"/"+table.getTableName().toLowerCase().replace("_","-")+"/removeFile',\n");
            urlBuilder.append("       "+"query:'/"+projectPath+"/"+table.getTableName().toLowerCase().replace("_","-")+"/query',\n");
            jsonTemp = jsonTemp.replace("${url}",urlBuilder.toString());
            List<CwDynTableColumn>  columns = cwDynTableColumnMapper.selectByTabId(table.getId());
            Map<String,Object> map = new HashMap<>();
            columns.forEach(col->{
                map.put("field",col.getColumnName());
                map.put("title",col.getColumnComments());
                map.put("align","center");
                map.put("queryType","input");
                map.put("set",!isNormalField(col.getColumnName()));
                map.put("require",false);
                map.put("query",false);
                map.put("width",150);
                map.put("hide",isNormalField(col.getColumnName()));
                stringBuilder.append("        "+JSON.toJSONString(map)).append(",\n");
            });
            String json = jsonTemp.replace("${columns}",stringBuilder.toString());
            if(!StringUtil.isNoneEmpty(table.getCtrlScript())){
                cwDynTableNameMapper.updateCtrlScript(json,table.getId());
            }
            //cwDynTableNameMapper.updateCtrlScript(json,table.getId());
        });
        return Result.ok();
    }

    private static boolean isNormalField(String field){
        if("CREATEUSER".equals(field.replace("_","").toUpperCase()))
            return true;
        if("CREATETIME".equals(field.replace("_","").toUpperCase()))
            return true;
        if("ID".equals(field.replace("_","").toUpperCase()))
            return true;
        if("LASTMODIFYUSER".equals(field.replace("_","").toUpperCase()))
            return true;
        if("STATUS".equals(field.replace("_","").toUpperCase()))
            return true;
        if("LASTMODIFYTIME".equals(field.replace("_","").toUpperCase()))
            return true;
        if("PERMISSION".equals(field.replace("_","").toUpperCase()))
            return true;
        return false;
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteById(String id) {
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.addWhere("TABLE_ID", SqlCondition.EQ,id);
        SqlQuery query = SqlQuery.createQuery().addWhere("ID", SqlCondition.EQ,id);
        CwDynTableName cwDynTableName = find(query);
        // throw new BussinessException("没有指定的映射脚本");

        SqlQuery sqlQuery1 = SqlQuery.createQuery().addWhere("ID",SqlCondition.EQ,id);
        Result<List<Map<String,Object>>> relationRes = query(sqlQuery1);
        if(relationRes==null || !relationRes.isSuccess() ||relationRes.getData()==null || relationRes.getData().size()==0)
            throw new BussinessException("不存在页面");

        Map<String,Object> map = relationRes.getData().get(0);
        String table = tableName()+"_HIS";
        if(map!=null && map.size()>0){
            map.put("SOURCE_ID",map.get("ID"));
            map.put("ID",BaseUtil.getUUID());
            SqlInsert sqlInsert = new SqlInsert();
            sqlInsert.setTableName(table);
            sqlInsert.setData(map);
            createBaseComponent(sqlInsert);
        }
        cwDynTableNameMapper.deleteByPrimaryKey(id);
        cwDynTableColumnService.delete(sqlQuery);
        cwDynTableMapperService.delete(sqlQuery);
        //cwDynTableMapperService
        List<CwDynTableMapper> res = cwDynTableMapperService.multiFind(sqlQuery);
        if(res.size()>0){
            String mark = globalMainConfig.getGlobalMainProjectName();
            if(!StringUtil.isNoneEmpty(mark))
                mark = SqlString.MAPPER_PREFIX;
            else mark=mark+":"+SqlString.MAPPER_PREFIX;
            final  String key = mark;
            List<Map<String,Object>> objMaps = MapToObjectUtils.objectsToUpperCaseMaps(res,true);
            String mapperTable = CwDynTableMapper.getTableName(CwDynTableMapper.class)+"_HIS";
            objMaps.forEach(c->{
                //c.put("ID",BaseUtil.getUUID());
                c.put("LAST_MODIFY_TIME",new Date());
            });
            SqlInserts sqlInserts = new SqlInserts();
            sqlInserts.setTableName(mapperTable);
            sqlInserts.setData(objMaps);
            cwDynTableMapperService.createBaseComponents(sqlInserts);
            res.forEach(c->{

                if(StringUtil.isNoneEmpty(c.getBizCode()) && StringUtil.isNoneEmpty(c.getScript())){
                    redisClientService.hashDel(key+cwDynTableName.getTableMapper(),c.getBizCode());
                }
            });
        }
        return Result.ok(true);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateById(Map<String, Object> baseComp) {
        CwDynTableName cwBizDefinedRelation = MapToObjectUtils.mapper(baseComp,CwDynTableName.class);
        if(StringUtil.isNoneEmpty(cwBizDefinedRelation.getCtrlScript())){
            SqlQuery sqlQuery = SqlQuery.createQuery().addWhere("ID",SqlCondition.EQ,cwBizDefinedRelation.getId());
            Result<List<Map<String,Object>>> relationRes = query(sqlQuery);
            if(relationRes==null || !relationRes.isSuccess() ||relationRes.getData()==null || relationRes.getData().size()==0)
                throw new BussinessException("不存在页面");

            Map<String,Object> map = relationRes.getData().get(0);
            String table = tableName()+"_HIS";
            if(map!=null && map.size()>0){
                map.put("SOURCE_ID",map.get("ID"));
                map.put("ID",BaseUtil.getUUID());
                SqlInsert sqlInsert = new SqlInsert();
                sqlInsert.setTableName(table);
                sqlInsert.setData(map);
                createBaseComponent(sqlInsert);
            }

        }
        return super.updateById(baseComp);
    }

    public static String convert(String name, boolean isNull){
        StringBuilder stringBuilder = new StringBuilder();
        //全部是小写或大写+数字
        boolean isAllUpperCase = true;
        boolean isAllLowerCase = true;
        for (int i=0;i<name.length();i++){
            char chr= name.charAt(i);
            if(Character.isUpperCase(chr))
            {
                isAllLowerCase = false;
                stringBuilder.append("-"+chr);
                continue;
            }
            else if(Character.isLowerCase(chr))
                isAllUpperCase = false;
            stringBuilder.append(chr);
        }
        String keyStr ="";
        if(isAllUpperCase){
            keyStr = name;
        }
        else if(isAllLowerCase){
            keyStr = name.toUpperCase();
        }
        else
            keyStr = stringBuilder.toString().toUpperCase();
        if(keyStr.startsWith("-"))
            return keyStr.toLowerCase().substring(1);
        return keyStr.toLowerCase();
    }
}
