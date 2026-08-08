package com.cw.data.component.mapper;

import com.chr.base.BaseMapper;
import com.cw.data.component.model.CwDynTableDatabase;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwDynTableDatabaseMapper extends BaseMapper<CwDynTableDatabase> {
    CwDynTableDatabase selectByDsIdAndDbName(String dsId,String databaseName);
}