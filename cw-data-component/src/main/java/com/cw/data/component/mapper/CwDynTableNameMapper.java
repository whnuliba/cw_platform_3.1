package com.cw.data.component.mapper;

import com.chr.base.BaseMapper;
import com.cw.data.component.model.CwDynTableName;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CwDynTableNameMapper extends BaseMapper<CwDynTableName> {
    CwDynTableName selectByTableName(String dbId,String tableName);
    List<CwDynTableName> selectByTableNameByDbId(String dbId);
    int updateCtrlScript(String ctrlScript,String id);
}
