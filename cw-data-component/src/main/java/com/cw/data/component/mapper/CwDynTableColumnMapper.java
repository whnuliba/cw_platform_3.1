package com.cw.data.component.mapper;

import com.chr.base.BaseMapper;
import com.cw.data.component.model.CwDynTableColumn;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CwDynTableColumnMapper  extends BaseMapper<CwDynTableColumn> {
    List<CwDynTableColumn> selectByTableName(String dsName,String databaseName,String tableName);
    List<CwDynTableColumn>  selectByTabId(String tableId);
    int batchInsert(List<CwDynTableColumn> list);
    int deleteByTabId(String tableId);
}