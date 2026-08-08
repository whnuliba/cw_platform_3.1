package com.cw.data.component.mapper;

import com.chr.base.BaseMapper;
import com.cw.data.component.model.CwDataComponentAttribute;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwDataComponentAttributeMapper  extends BaseMapper<CwDataComponentAttribute> {
}