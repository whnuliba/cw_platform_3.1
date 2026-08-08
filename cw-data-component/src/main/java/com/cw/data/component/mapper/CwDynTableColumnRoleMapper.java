package com.cw.data.component.mapper;

import com.chr.base.BaseMapper;
import com.cw.data.component.model.CwDynTableColumnRole;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwDynTableColumnRoleMapper  extends BaseMapper<CwDynTableColumnRole> {
 int deleteByColumnId(String columnId);
}