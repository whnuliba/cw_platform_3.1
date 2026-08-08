package com.cw.data.component.service.impl;

import com.chr.common.Assert;
import com.chr.common.CurrentUserInfoHolder;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.sso.entity.RoleInfo;
import com.chr.sso.entity.UserInfo;
import com.chr.sso.utils.SSOUtils;
import com.cw.base.eo.*;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.dto.FieldRoleDto;
import com.cw.data.component.mapper.CwDynTableColumnRoleMapper;
import com.cw.data.component.mapper.CwDynTableNameMapper;
import com.cw.data.component.model.CwDynTableColumnRole;
import com.cw.data.component.model.CwDynTableNameRole;
import com.cw.data.component.service.CwDynTableColumnRoleService;
import com.cw.data.component.service.CwDynTableNameRoleService;
import org.springframework.aop.framework.AopContext;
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
 * @Description: CwDynTableColumnRoleServiceImpl
 * @Date: Create in 11:09 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwDynTableColumnRoleServiceImpl  extends BaseComponentServiceImpl<CwDynTableColumnRoleMapper, CwDynTableColumnRole> implements CwDynTableColumnRoleService {
    @Autowired
    private CwDynTableColumnRoleMapper cwDynTableColumnRoleMapper;

    @Autowired
    private CwDynTableNameRoleService cwDynTableNameRoleService;

    @Autowired
    private CwDynTableNameMapper cwDynTableNameMapper;
    @Override
    protected CwDynTableColumnRoleMapper mapper() {
        return cwDynTableColumnRoleMapper;
    }

    @Override
    protected CwDynTableColumnRole defaultModel() {
        return new CwDynTableColumnRole();
    }

    @Override
    protected String tableName() {
        return CwDynTableColumnRole.getTableName(CwDynTableColumnRole.class);
    }

    @Override
    protected Connection connection() {
        return null;
    }

    @Override
    public Result queryFieldBizCodeAndRole(String bizCode) {
        //SqlQuery
        String viewName = "V_CW_DYN_TABLE_COLUMN_ROLE";
        SqlQuery sqlQuery = new SqlQuery();
        UserInfo userInfo = SSOUtils.getUserInfo();
        if(userInfo==null)
            throw new BussinessException("用户未登录，或用户会话失效，获取用户失败");
        List<RoleInfo> roleInfos = userInfo.getRoles();
        if(roleInfos==null || roleInfos.size()==0)
            return Result.ok(false,"角色不存在",null);
        List<String> roles = roleInfos.stream().map(c->c.getRoleCode()).collect(Collectors.toList());
        sqlQuery.setTableName(viewName);
        sqlQuery.addWhere("ROLE_CODE", SqlCondition.IN,roles);
        sqlQuery.addWhere("BIZ_CODE",SqlCondition.EQ,bizCode);
        return query(sqlQuery);
    }

    @Override
    public Result queryFieldBizCodeAndRole(String tableId, String roleCode) {
        String viewName = "V_CW_DYN_TABLE_COLUMN_ROLE";
        Assert.notEmpty(tableId,"业务编码不能为空");
        Assert.notEmpty(roleCode,"角色编码不能为空");
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.setTableName(viewName);
        sqlQuery.addWhere("ROLE_CODE", SqlCondition.EQ,roleCode);
        sqlQuery.addWhere("TABLE_ID",SqlCondition.EQ,tableId);
        return query(sqlQuery);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result saveFieldRole(FieldRoleDto fieldRoleDto) {
        //判断是创建还是新增
        Map<String,Object> tableRoleMap = new HashMap<>();
        SqlQuery sqlQuery = new SqlQuery();
        Assert.notEmpty(fieldRoleDto.getTableName(),"表不能为空!");
        Assert.notEmpty(fieldRoleDto.getRoleCode(),"角色不能为空!");
        Assert.notEmpty(fieldRoleDto.getTableId(),"表ID不能为空");
        sqlQuery.setTableName(CwDynTableNameRole.getTableName(CwDynTableNameRole.class));
        sqlQuery.addWhere("TABLE_ID",SqlCondition.EQ,fieldRoleDto.getTableId())
                .addWhere("ROLE_CODE",SqlCondition.EQ,fieldRoleDto.getRoleCode());
        Result<List<Map<String,Object>>> result = cwDynTableNameRoleService.query(sqlQuery);
        List<Map<String,Object>> roleMap = result.getData();
        boolean alreadyExists = true;
        String tableRoleId = "";
        if(roleMap==null || roleMap.size()==0)
        {
            //需要创建
            SqlInsert sqlInsert = new SqlInsert();
            initCreateMap(setBaseField(),tableRoleMap);
            tableRoleMap.put("TABLE_NAME",fieldRoleDto.getTableName());
            tableRoleMap.put("TABLE_ID",fieldRoleDto.getTableId());
            tableRoleMap.put("ROLE_CODE",fieldRoleDto.getRoleCode());
            sqlInsert.setData(tableRoleMap);
            cwDynTableNameRoleService.createBaseComponent(sqlInsert);
            tableRoleId = tableRoleMap.get("ID").toString();
            alreadyExists = false;
        }else{
            initUpdateMap(setBaseField(),roleMap.get(0));
            cwDynTableNameRoleService.updateById(roleMap.get(0));
            tableRoleId = roleMap.get(0).get("ID").toString();
        }
        if(alreadyExists){
            SqlQuery delQuery = new SqlQuery();
            delQuery.setTableName(tableName());
            delQuery.addWhere("TABLE_ROLE_ID",SqlCondition.EQ,tableRoleId);
            delete(delQuery);
        }
        //创建部分
        CwDynTableColumnRoleService cwDynTableColumnRoleService = (CwDynTableColumnRoleService) AopContext.currentProxy();
        SqlInserts sqlInserts = new SqlInserts();
        final String table_id = tableRoleId;
        if( fieldRoleDto.getFields().size()>0){
            List<Map<String,Object>> columnRoleMapList = fieldRoleDto.getFields().stream().map(c->{

                Assert.notEmpty(c.getColumnName(),"列不能为空!");
                Assert.notEmpty(c.getColumnId(),"列ID不能为空!");
                Map<String,Object> map = new HashMap<>();
                map.put("COLUMN_NAME",c.getColumnName());
                map.put("COLUMN_ID",c.getColumnId());
                map.put("TABLE_ROLE_ID",table_id);
                initMap(setBaseField(),map);
                return map;
            }).collect(Collectors.toList());
            sqlInserts.setData(columnRoleMapList);
            cwDynTableColumnRoleService.createBaseComponents(sqlInserts);
        }
        return Result.ok(true);
    }
}
