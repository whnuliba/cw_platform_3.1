package com.cw.data.component.service.impl;

import com.chr.base.BaseUtil;
import com.chr.common.Assert;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.sso.entity.MenuInfo;
import com.chr.sso.utils.SSOUtils;
import com.cw.base.eo.*;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.base.utils.MapToObjectUtils;
import com.cw.data.component.DataConstant;
import com.cw.data.component.dto.RelationTree;
import com.cw.data.component.mapper.*;
import com.cw.data.component.model.*;
import com.cw.data.component.service.CwBizDefinedRelationService;
import com.cw.data.component.service.CwBizDefinedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: wanghao
 * @Description: CwBizDefinedRelationServiceImpl
 * @Date: Create in 18:46 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwBizDefinedRelationServiceImpl extends BaseComponentServiceImpl<CwBizDefinedRelationMapper, CwBizDefinedRelation> implements CwBizDefinedRelationService {
    @Autowired
    private CwBizDefinedRelationMapper cwBizDefinedRelationMapper;

    @Autowired
    private CwBizDefinedService cwBizDefinedService;
    @Autowired
    private CwDynTableNameMapper cwDynTableNameMapper;
    @Autowired
    private CwDynTableDatabaseMapper cwDynTableDatabaseMapper;
    @Autowired
    private CwDynTableDatasourceMapper cwDynTableDatasourceMapper;
    @Override
    protected CwBizDefinedRelationMapper mapper() {
        return cwBizDefinedRelationMapper;
    }

    @Override
    protected CwBizDefinedRelation defaultModel() {
        return new CwBizDefinedRelation();
    }

    @Override
    protected String tableName() {
        return CwBizDefinedRelation.getTableName(CwBizDefinedRelation.class);
    }

    @Override
    protected Connection connection() {
        return null;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateById(Map<String, Object> baseComp) {
        CwBizDefinedRelation cwBizDefinedRelation = MapToObjectUtils.mapper(baseComp,CwBizDefinedRelation.class);
        if(StringUtil.isNoneEmpty(cwBizDefinedRelation.getScript())){
            SqlQuery sqlQuery = SqlQuery.createQuery().addWhere("ID",SqlCondition.EQ,cwBizDefinedRelation.getId());
            CwBizDefinedRelation relation = find(sqlQuery);
            if(relation==null)
                throw new BussinessException("不存在页面");
            String table = tableName()+"_HIS";
            relation.updateInit();
            Map<String,Object> map = MapToObjectUtils.objectToUpperCaseMap(relation);
            if(map!=null && map.size()>0){
                map.put("SOURCE_ID",relation.getId());
                map.put("ID",BaseUtil.getUUID());
                SqlInsert sqlInsert = new SqlInsert();
                sqlInsert.setTableName(table);
                sqlInsert.setData(map);
                createBaseComponent(sqlInsert);
            }

        }
        return super.updateById(baseComp);
    }
    @Override
    public Result createBefore(Connection connection, SqlBound data) {
        SqlQuery sqlQuery = new SqlQuery();
        Map<String,Object> map = data.getParameterMap();
        if(!map.containsKey("RELATION_ID")  || map.get("RELATION_ID")==null)
            throw new BussinessException("关系ID不存在");
        String rId = map.get("RELATION_ID").toString();
        sqlQuery.addWhere("ID",SqlCondition.EQ,rId);
        Result<List<Map<String,Object>>> result = query(sqlQuery);
        List<Map<String,Object>> mapList =  result.getData();
        String bizId = "";
        if(!result.isSuccess() || mapList==null || mapList.size()==0)
        {
            bizId = map.get("ID").toString();

        }else{
            Map<String,Object> da = mapList.get(0);
            if(da ==null ||da.size()==0)
                throw new BussinessException("数据发生异常，可能是数据关系集没有找到指定的定义项目");
            if(!da.containsKey("BIZ_ID") || da.get("BIZ_ID")==null )
                throw new BussinessException("数据发生异常，可能是数据关系集没有找到指定的定义项目或BIZ_ID为空");
            bizId =da.get("BIZ_ID").toString();
        }
        map.put("BIZ_ID",bizId);
        return super.createBefore(connection, data);
    }

    @Override
    public Result createRelationTree() {
        SqlQuery sqlQuery = new SqlQuery();

        Result<List<Map<String,Object>>> defResult = cwBizDefinedService.query(sqlQuery);
        if(!defResult.isSuccess())
            throw new BussinessException("不存在已经定义的业务");

        List<RelationTree> relationTrees = new ArrayList<>();

        List<Map<String,Object>> biz = defResult.getData();
        if(biz==null|| biz.size()==0)
            return Result.ok(relationTrees);
        biz.forEach(c->{
            RelationTree relationTree = new RelationTree();
            relationTree.setData(c);
            relationTree.setPid("#");
            relationTree.setId(c.get("ID").toString());
            relationTrees.add(relationTree);
        });
        sqlQuery = new SqlQuery();
        Result<List<Map<String,Object>>> result = query(sqlQuery);
        if(!result.isSuccess())
            return Result.ok(new ArrayList<RelationTree>());
        List<Map<String,Object>> relax = result.getData();
        if(relax==null|| relax.size()==0)
            return Result.ok(relationTrees);
        relationTrees.forEach(c->{
            createTree(c,relax,c.getId());
        });
        return Result.ok(relationTrees);
    }

    @Override
    public Result queryRelationTreeByBiz(String defCode, String bizCode) {
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.addWhere("BIZ_CODE", SqlCondition.EQ,defCode);
        Result<List<Map<String,Object>>> defResult = cwBizDefinedService.query(sqlQuery);
        if(!defResult.isSuccess())
            throw new BussinessException("不存在已经定义的业务");
        List<Map<String,Object>> res = defResult.getData();
        if(res==null ||res.size()==0)
            throw new BussinessException("不存在已经定义的业务");
        sqlQuery = new SqlQuery();
        sqlQuery.addWhere("RELATION_ID", SqlCondition.EQ,res.get(0).get("ID").toString());
        sqlQuery.addWhere("BIZ_CODE", SqlCondition.EQ,bizCode);
        Result<List<Map<String,Object>>> result = query(sqlQuery);
        if(!result.isSuccess())
            throw new BussinessException("没有业务指定");
        if(result.getData()==null ||  result.getData().size()==0)
            throw new BussinessException("没有业务指定");
        //获取到BIZ_ID
        sqlQuery = new SqlQuery();
        sqlQuery.addWhere("BIZ_ID",SqlCondition.EQ, result.getData().get(0).get("BIZ_ID"));
        Result<List<Map<String,Object>>> result1 = query(sqlQuery);
        List<Map<String,Object>> relax = result1.getData();
        List<RelationTree> relationTrees = new ArrayList<>();
        RelationTree treeRoot = new RelationTree();
        treeRoot.setId(result.getData().get(0).get("ID").toString());
        treeRoot.setData(result.getData().get(0));
        relationTrees.add(treeRoot);
        relationTrees.forEach(c->{
            createTree(c,relax,c.getId());
        });
        return  Result.ok(relationTrees);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createPageView(String ds, String relaxCode,String menuGroup,String orgCode) {

        Assert.notEmpty(ds,"数据库不能为空");
        Assert.notEmpty(relaxCode,"主关系业务编码不能为空");
        //获取配置的数据源 1
        CwDynTableDatasource cwDynTableDatasource =  cwDynTableDatasourceMapper.selectByDsName(ds);
        if(cwDynTableDatasource==null)
            throw new BussinessException("没有配置数据源");

        //通过数据库地址标识获取到数据源
        CwDynTableDatabase cwDynTableDatabase =cwDynTableDatabaseMapper.selectByDsIdAndDbName(cwDynTableDatasource.getId(),ds);
        if(cwDynTableDatabase ==null)
            throw new BussinessException("没有配置数据库");
        List<CwDynTableName> cwDynTableNames = cwDynTableNameMapper.selectByTableNameByDbId(cwDynTableDatabase.getId());
        SqlQuery sqlQuery = SqlQuery.createQuery().addWhere("BIZ_CODE",SqlCondition.EQ,relaxCode);
        CwBizDefined cwBizDefined = cwBizDefinedService.find(sqlQuery);
        if(cwBizDefined==null)
            throw new BussinessException("没有建立主页面关系");
        List<Map<String,Object>> inserts = new ArrayList<>();

        //菜单组件
        String component = "/cw/CwPageView";
        List<MenuInfo> menuInfos = new ArrayList<>();

        cwDynTableNames.forEach(table->{

            SqlQuery sqlQuery1 = SqlQuery.createQuery().addWhere("BIZ_CODE",SqlCondition.EQ,table.getTableName().toLowerCase());
            CwBizDefinedRelation relation = find(sqlQuery1);
            if(relation!=null && StringUtil.isNoneEmpty(relation.getScript()))
                return;
            String json = DataConstant.relaxPadeViewTemplate.replace("${bizCode}",table.getBizCode());
            if(relation!=null && !StringUtil.isNoneEmpty(relation.getScript())){
                relation.setScript(json);
                Map<String,Object> map = MapToObjectUtils.objectToUpperCaseMap(relation);
                updateById(map);
                return;
            }
            CwBizDefinedRelation cwBizDefinedRelation = new CwBizDefinedRelation();
            cwBizDefinedRelation.setBizCode(table.getTableName().toLowerCase());
            MenuInfo menuInfo = new MenuInfo();
            menuInfo.setComponent(component);
            menuInfo.setMenuRoute(component+"/"+table.getTableName().toLowerCase());
            menuInfo.setScope("1");
            menuInfo.setMenuType(0);
            menuInfo.setStatus(1);
            menuInfo.setSort(0);
            menuInfo.setMenuName(table.getTableComments());
            menuInfo.setUdf1("true");
            menuInfo.setPlatform("[\"ALL\"]");
            String menuId = BaseUtil.getUUID();
            menuInfo.setPid(menuGroup);
            menuInfo.setOrgId(orgCode);
            menuInfo.setMenuGroup(menuGroup);
            menuInfo.setId(menuId);
            menuInfo.setHref(component+"/"+table.getTableName().toLowerCase());
            menuInfos.add(menuInfo);
            //创建功能菜单,菜单按钮
            for (int i = 0 ;i<DataConstant.funcMenu.length;i++){
                MenuInfo menuInfo1 = new MenuInfo();
                menuInfo1.setComponent("/"+table.getTableName().toLowerCase().replace("_","-")+"/"+DataConstant.funcMenu[i]);
                menuInfo1.setMenuRoute("/"+table.getTableName().toLowerCase().replace("_","-")+"/"+DataConstant.funcMenu[i]);
                menuInfo1.setMenuName(DataConstant.funcMenuName[i]);
                menuInfo1.setScope("1");
                menuInfo1.setMenuType(1);
                menuInfo1.setStatus(1);
                menuInfo1.setUdf1("true");
                menuInfo1.setSort(0);
                menuInfo1.setPlatform("[\"ALL\"]");
                menuInfo1.setPid(menuId);
                menuInfo1.setId(BaseUtil.getUUID());
                menuInfo1.setOrgId(orgCode);
                menuInfo1.setMenuGroup(menuGroup);
                menuInfo1.setHref(component+"/"+table.getTableName().toLowerCase().replace("_","-"));
                menuInfos.add(menuInfo1);
            }
            cwBizDefinedRelation.setRelationId(cwBizDefined.getId());
            cwBizDefinedRelation.setBizName(table.getTableComments());
            cwBizDefinedRelation.saveInit();
            cwBizDefinedRelation.setId(BaseUtil.getUUID());
            cwBizDefinedRelation.setBizId(cwBizDefinedRelation.getId());
            cwBizDefinedRelation.setScript(json);
            Map<String,Object> map = MapToObjectUtils.objectToUpperCaseMap(cwBizDefinedRelation);
            //cwBizDefinedRelationMapper.insert(cwBizDefinedRelation);

            inserts.add(map);
            //createBaseComponent(sqlInsert);
        });
        if(inserts.size()>0){
            SqlInserts sqlInsert = new SqlInserts();
            sqlInsert.setData(inserts);
            createBaseComponents(sqlInsert);
        }
        //生成菜单信息
        if(StringUtil.isNoneEmpty(menuGroup)&&StringUtil.isNoneEmpty(orgCode))
        {
            Result result =SSOUtils.createBatchMenu(menuInfos);
            if(!result.isSuccess()){
                throw new BussinessException("创建页面和菜单失败 : "+result.getMessage());
            }
        }
        return Result.ok();
    }

    private void createTree(RelationTree tree,List<Map<String,Object>> data,String pid){
        List<Map<String,Object>> ls = data.stream().filter(c->pid.equals(c.get("RELATION_ID"))).collect(Collectors.toList());
        if(ls==null && ls.size()==0)
            return;
        List<RelationTree> relationTrees = new ArrayList<>();
        tree.setChildren(relationTrees);
        ls.stream().forEach(c->{
            RelationTree relationTree = new RelationTree();
            relationTree.setData(c);
            relationTree.setPid(c.get("RELATION_ID").toString());
            relationTree.setId(c.get("ID").toString());
            relationTrees.add(relationTree);
            createTree(relationTree,data,c.get("ID").toString());
        });
    }

    @Override
    public Result deleteById(String id) {
        SqlQuery sqlQuery =SqlQuery.createQuery()
                .addWhere("RELATION_ID",SqlCondition.EQ,id);
        Result<List<Map<String,Object>>> result = query(sqlQuery);
        if(result.isSuccess() && result.getData()!=null && result.getData().size()!=0)
            throw new BussinessException("当前还有子类页面，不可直接删除");
        SqlQuery sqlQuery1 = SqlQuery.createQuery().addWhere("ID",SqlCondition.EQ,id);
        CwBizDefinedRelation relation = find(sqlQuery1);
        if(relation==null)
            throw new BussinessException("不存在页面");
        String table = tableName()+"_HIS";
        relation.updateInit();
        Map<String,Object> map = MapToObjectUtils.objectToUpperCaseMap(relation);
        if(map!=null && map.size()>0){
            map.put("SOURCE_ID",relation.getId());
            map.put("ID",BaseUtil.getUUID());
            SqlInsert sqlInsert = new SqlInsert();
            sqlInsert.setTableName(table);
            sqlInsert.setData(map);
            createBaseComponent(sqlInsert);
        }
        return super.deleteById(id);
    }
}
