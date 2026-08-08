package com.cw.data.component.service.impl;

import com.chr.common.Assert;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.cw.base.eo.SqlInserts;
import com.cw.base.eo.SqlQuery;
import com.cw.base.service.BaseComponentServiceImpl;
import com.cw.data.component.mapper.CwPmsProjectItemUserMapper;
import com.cw.data.component.model.CwPmsProjectItemUser;
import com.cw.data.component.service.CwPmsProjectItemUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: CwPmsProjectItemUserServiceImpl
 * @Date: Create in 9:05 2024/2/22
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwPmsProjectItemUserServiceImpl  extends BaseComponentServiceImpl<CwPmsProjectItemUserMapper, CwPmsProjectItemUser> implements CwPmsProjectItemUserService {
    @Autowired
    private CwPmsProjectItemUserMapper cwPmsProjectItemUserMapper;
    @Override
    protected CwPmsProjectItemUserMapper mapper() {
        return cwPmsProjectItemUserMapper;
    }

    @Override
    protected CwPmsProjectItemUser defaultModel() {
        return new CwPmsProjectItemUser();
    }

    @Override
    protected String tableName() {
        return CwPmsProjectItemUser.getTableName(CwPmsProjectItemUser.class);
    }

    @Override
    protected Connection connection() {
        return null;
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result createBaseComponents(SqlInserts data) {
        //先删除用户再创建
        List<Map<String,Object>> mapList = data.getData();
        if(mapList==null || mapList.size()==0)
            throw new BussinessException("传入的参数不能为空");
        Map<String,Object> map =  mapList.get(0);
        if(!map.containsKey("ITEM_ID"))
            throw new BussinessException("没有上传任务 ITEM_ID");
        Assert.notEmpty(map.get("ITEM_ID"),"ITEM_ID不存在或为空");
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.addWhere("ITEM_ID","=",map.get("ITEM_ID"));
        delete(sqlQuery);
        return super.createBaseComponents(data);
    }
}
