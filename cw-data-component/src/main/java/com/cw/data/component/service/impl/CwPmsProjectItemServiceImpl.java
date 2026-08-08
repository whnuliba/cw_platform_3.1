package com.cw.data.component.service.impl;

import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.cw.base.eo.*;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.base.utils.TableUtils;
import com.cw.data.component.mapper.CwDynTableNameMapper;
import com.cw.data.component.mapper.CwPmsProjectItemMapper;
import com.cw.data.component.model.CwDynTableName;
import com.cw.data.component.model.CwPmsProjectItem;
import com.cw.data.component.service.CwPmsProjectItemService;
import com.cw.data.component.service.CwPmsProjectItemUserService;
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
 * @Description: CwPmsProjectItemServiceImpl
 * @Date: Create in 9:04 2024/2/22
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwPmsProjectItemServiceImpl extends BaseComponentServiceImpl<CwPmsProjectItemMapper, CwPmsProjectItem> implements CwPmsProjectItemService {
    @Autowired
    private CwPmsProjectItemMapper cwPmsProjectItemMapper;
    @Autowired
    private CwPmsProjectItemUserService  cwPmsProjectItemUserService;
    @Override
    protected CwPmsProjectItemMapper mapper() {
        return cwPmsProjectItemMapper;
    }

    @Override
    protected CwPmsProjectItem defaultModel() {
        return new CwPmsProjectItem();
    }

    @Override
    protected String tableName() {
        return CwPmsProjectItem.getTableName(CwPmsProjectItem.class);
    }

    @Override
    protected Connection connection() {
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createBaseComponents(SqlInserts data) {
        // 处理重新保存事项
        // 删除历史项目
        List<Map<String,Object>> itemList = data.getData();
        if(itemList==null || itemList.size()==0)
            throw new BussinessException("需要保存的参数不能为空");
        List<String> ids = new ArrayList<>();
        for(Map<String,Object> item: itemList){
            if(!item.containsKey("PROJECT_ID") || !StringUtil.isNoneEmpty(item.get("PROJECT_ID").toString()))
            {
                throw new BussinessException("创建的任务没有包含项目ID");
            }
            if(StringUtil.isNoneEmpty(item.get("PROJECT_ID").toString()))
                ids.add(item.get("PROJECT_ID").toString());
        }
        List<String> distinctId = ids.stream().distinct().collect(Collectors.toList());
        if(distinctId.size()!=1){
            throw new BussinessException("当前创建的任务项目中存在不同的项目ID");
        }
        SqlQuery queryWhere = new SqlQuery();
        queryWhere.addWhere("PROJECT_ID","=",distinctId.get(0));
        Result<List<Map<String,Object>>> mapLstResult = query(queryWhere);

        List<Map<String,Object>> mapLst = mapLstResult.getData();
        Map<String,Map<String,Object>> allStoreMap = mapLst.stream().collect(Collectors.toMap(c->c.get("ID").toString(),k->k,(k1,k2)->k2));
        List<String> storeIds = mapLst.stream().map(c->c.get("ID").toString()).collect(Collectors.toList());

        Map<String,Map<String,Object>> allItemMap = itemList.stream()
                .filter(c->c.containsKey("ID")&&StringUtil.isNoneEmpty(c.get("ID").toString()))
                .collect(Collectors.toMap(k->k.get("ID").toString(),v->v,(k1,k2)->k2));
        List<String> itemIds = itemList.stream().filter(c->c.containsKey("ID")&&StringUtil.isNoneEmpty(c.get("ID").toString())).map(c->c.get("ID").toString()).collect(Collectors.toList());
        //需要删除得
        //需要更新的
        List<String> storeDelIds = new ArrayList<>();
        List<Map<String,Object>> storeUpdateIds = new ArrayList<>();

        storeIds.forEach(c->{
            if(!itemIds.contains(c))
            {
                storeDelIds.add(c);
            }else{
                storeUpdateIds.add(allItemMap.get(c));
            }
        });
        //需要新增的
        List<Map<String,Object>> addItemlist = itemList.stream().filter(c->!c.containsKey("ID") || c.get("ID")==null || !StringUtil.isNoneEmpty(c.get("ID").toString())).map(c->c).collect(Collectors.toList());
        SqlQuery deleteQuery = new SqlQuery();
        deleteQuery.addWhere("ID",SqlCondition.IN,storeDelIds);
        if(storeDelIds.size()>0){
            delete(deleteQuery);
        }


        //同步删除用户
        //cwPmsProjectItemUserService
        SqlQuery deleteUserQuery = new SqlQuery();
        deleteUserQuery.addWhere("ITEM_ID",SqlCondition.IN,storeDelIds);
        if(storeDelIds.size()>0){
            cwPmsProjectItemUserService.delete(deleteUserQuery);
        }

        storeUpdateIds.forEach(c->{
            updateById(c);
        });
        List<Map<String, Object>> baseComp =addItemlist;// data.getData();
        String tableName = StringUtil.isNoneEmpty(data.getDsName())? data.getTableName() : tableName();
        boolean isAuth = data.isAuth()?data.isAuth():tableIsAuth();

        List<String> columns =  TableUtils.getColumns(tableName,isAuth);
        if(columns.size()==0)
            throw new BussinessException("字段不存在");
        baseComp.forEach(c->initCreateMap(setBaseField(),c));
        Connection connection = null;
        try {
            connection = getConnectionStatus().getConnection();
            SqlBound sqlBound = new SqlBound(tableName,columns,baseComp, SqlType.MYSQL, SqlExecuteType.INSERT,null);
            SqlExecutor.executeBatchInsert(connection,sqlBound);
        } catch (Exception e) {
            throw new BussinessException("执行失败:"+e.getMessage());
        }
        return Result.ok(true);
    }
}
