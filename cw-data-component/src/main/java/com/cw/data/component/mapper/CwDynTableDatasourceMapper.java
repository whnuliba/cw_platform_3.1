package com.cw.data.component.mapper;

import com.chr.base.BaseMapper;
import com.cw.data.component.model.CwDataComponent;
import com.cw.data.component.model.CwDynTableDatasource;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwDynTableDatasourceMapper extends BaseMapper<CwDynTableDatasource> {
    CwDynTableDatasource selectByDsName(String dsName);
}