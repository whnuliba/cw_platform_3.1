package com.cw.data.component.service.impl;

import com.chr.cache.RedisClientService;
import com.chr.common.Assert;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.common.utils.MapUtils;
import com.cw.base.config.GlobalMainConfig;
import com.cw.base.eo.SqlCondition;
import com.cw.base.eo.SqlInsert;
import com.cw.base.eo.SqlQuery;
import com.cw.base.eo.SqlString;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.base.utils.TableUtils;
import com.cw.data.component.mapper.CwDynTableMapperMapper;
import com.cw.data.component.model.CwDynTableMapper;
import com.cw.data.component.model.CwDynTableName;
import com.cw.data.component.service.CwDynTableMapperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: CwDynTableMapperServiceImpl
 * @Date: Create in 8:24 2024/1/5
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDynTableMapperServiceImpl  extends BaseComponentServiceImpl<CwDynTableMapperMapper, CwDynTableMapper> implements CwDynTableMapperService {
    @Autowired
    private CwDynTableMapperMapper cwDynTableMapperMapper;

    @Autowired
    private RedisClientService redisClientService;
    @Autowired
    private GlobalMainConfig globalMainConfig;
    @Override
    protected CwDynTableMapperMapper mapper() {
        return cwDynTableMapperMapper;
    }

    @Override
    protected CwDynTableMapper defaultModel() {
        return new CwDynTableMapper();
    }
    @Override
    protected String tableName() {
        return CwDynTableMapper.getTableName(CwDynTableMapper.class);
    }
    @Override
    protected Connection connection() {
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateById (Map<String, Object> mapData) {
        Result result =  super.updateById(mapData);
        Result<List<Map<String,Object>>> map = queryById(mapData.get("ID").toString());
        if(!map.isSuccess() || map.getData()==null || map.getData().size()==0)
            throw new BussinessException("映射关系不存在");
        Map<String,Object> tableMapper = map.getData().get(0);
        //创建redis
        SqlQuery delQuery = new SqlQuery();
        delQuery.setTableName(TableUtils.getTableNameByAnnotation(CwDynTableName.class));
        delQuery.addWhere("ID", SqlCondition.EQ,tableMapper.get("TABLE_ID"));
        Result<List<Map<String,Object>>> tnRes  = query(delQuery);
        if(!tnRes.isSuccess())
            throw new BussinessException("01 不存在业务模型ID"+ tableMapper.get("TABLE_ID"));
        List<Map<String,Object>>  tnList=tnRes.getData();
        if(tnList==null && tnList.size()==0)
            throw new BussinessException("02 不存在业务模型ID"+ tableMapper.get("TABLE_ID"));
        Map<String,Object> tnMap = tnList.get(0);
        Object modeObj = tnMap.get("TABLE_MAPPER");
        if(modeObj==null)
            throw new BussinessException("03 不存在业务模型ID"+ tableMapper.get("TABLE_ID"));
        //创建redis
        if(!tableMapper.containsKey("BIZ_CODE"))
            throw new BussinessException("映射关系的业务编码BIZ_CODE不能为空");
        String mark = globalMainConfig.getGlobalMainProjectName();
        if(!StringUtil.isNoneEmpty(mark))
            mark = SqlString.MAPPER_PREFIX;
        else mark=mark+":"+SqlString.MAPPER_PREFIX;
        if(mapData.containsKey("SCRIPT") && (mapData.get("SCRIPT")==null || !StringUtil.isNoneEmpty(mapData.get("SCRIPT").toString()))){
            redisClientService.hashDel(mark+modeObj.toString(),tableMapper.get("BIZ_CODE"));
            return result;
        }
        redisClientService.hashPut(mark+modeObj.toString(),tableMapper.get("BIZ_CODE"),mapData.get("SCRIPT"));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteById(String id) {
        Result<List<Map<String,Object>>> map = queryById(id);
        if(!map.isSuccess() || map.getData()==null || map.getData().size()==0)
            throw new BussinessException("映射关系不存在");
        Map<String,Object> tableMapper = map.getData().get(0);
        //创建redis
        SqlQuery delQuery = new SqlQuery();
        delQuery.setTableName(TableUtils.getTableNameByAnnotation(CwDynTableName.class));
        delQuery.addWhere("ID", SqlCondition.EQ,tableMapper.get("TABLE_ID"));
        Result<List<Map<String,Object>>> tnRes  = query(delQuery);
        if(!tnRes.isSuccess())
            throw new BussinessException("01 不存在业务模型ID"+ tableMapper.get("TABLE_ID"));
        List<Map<String,Object>>  tnList=tnRes.getData();
        if(tnList==null && tnList.size()==0)
            throw new BussinessException("02 不存在业务模型ID"+ tableMapper.get("TABLE_ID"));
        Map<String,Object> tnMap = tnList.get(0);
        Object modeObj = tnMap.get("TABLE_MAPPER");
        if(modeObj==null)
            throw new BussinessException("03 不存在业务模型ID"+ tableMapper.get("TABLE_ID"));
        //创建redis
        if(!tableMapper.containsKey("BIZ_CODE"))
            throw new BussinessException("映射关系的业务编码BIZ_CODE不能为空");
        String mark = globalMainConfig.getGlobalMainProjectName();
        if(!StringUtil.isNoneEmpty(mark))
            mark = SqlString.MAPPER_PREFIX;
        else mark=mark+":"+SqlString.MAPPER_PREFIX;
        redisClientService.hashDel(mark+modeObj.toString(),tableMapper.get("BIZ_CODE"));
        Result result = super.deleteById(id);
        return result;
    }

    @Override
    public Result refreshCache(Map<String, Object> data) {
        if(data==null)
            throw new BussinessException("传入参数不能为空");
        if(!MapUtils.hasValueByStringKey(data,"ID"))
            throw new BussinessException("没有映射编码ID");
        if(!MapUtils.hasValueByStringKey(data,"TABLE_MAPPER"))
            throw new BussinessException("没有映射编码TABLE_MAPPER");
        SqlQuery sqlQuery= new SqlQuery();
        sqlQuery.addWhere("TABLE_ID", SqlCondition.EQ,data.get("ID"));
        List<CwDynTableMapper> res = multiFind(sqlQuery);
        if(res.size()==0)
            throw new BussinessException("没有指定的映射脚本");
        String mark = globalMainConfig.getGlobalMainProjectName();
        if(!StringUtil.isNoneEmpty(mark))
            mark = SqlString.MAPPER_PREFIX;
        else mark=mark+":"+SqlString.MAPPER_PREFIX;
        final  String key = mark;
        res.forEach(c->{
            if(StringUtil.isNoneEmpty(c.getBizCode()) && StringUtil.isNoneEmpty(c.getScript())){
                redisClientService.hashPut(key+data.get("TABLE_MAPPER").toString(),c.getBizCode(),c.getScript());
            }
        });
        return Result.ok();
    }

    @Override
    public Result pullScript(String mapperName,String bizCode) {
        Assert.notEmpty(bizCode,"BizCode不能为空");
        Assert.notEmpty(mapperName,"mapperName不能为空");
        SqlQuery sqlQuery= new SqlQuery();
        //sqlQuery.addWhere("TABLE_MAPPER", SqlCondition.EQ, mapperName);
        sqlQuery.addWhere("BIZ_CODE", SqlCondition.EQ, bizCode);
        CwDynTableMapper res = find(sqlQuery);
        if(res==null)
            return Result.failure("没有指定的映射脚本");
        String mark = globalMainConfig.getGlobalMainProjectName();
        if(!StringUtil.isNoneEmpty(mark))
            mark = SqlString.MAPPER_PREFIX;
        else mark=mark+":"+SqlString.MAPPER_PREFIX;
        final  String key = mark;
        redisClientService.hashPut(key+mapperName,res.getBizCode(),res.getScript());
        return Result.ok(res.getScript());
    }

    @Override
    public Result pullScriptByMapper(String mapperName, String bizCode) {
        Assert.notEmpty(bizCode,"BizCode不能为空");
        Assert.notEmpty(mapperName,"mapperName不能为空");
        SqlQuery sqlQuery= new SqlQuery();
        //sqlQuery.addWhere("TABLE_MAPPER", SqlCondition.EQ, mapperName);
        sqlQuery.addWhere("BIZ_CODE", SqlCondition.EQ, bizCode);
        Result<Map<String,Object>> res = query(sqlQuery);
        if(res==null)
            return Result.failure("没有指定的映射脚本");

        return  refreshCache(res.getData());
    }
}
