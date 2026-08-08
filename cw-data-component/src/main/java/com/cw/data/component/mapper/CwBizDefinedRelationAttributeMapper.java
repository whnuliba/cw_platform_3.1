package com.cw.data.component.mapper;

import com.chr.base.BaseMapper;
import com.cw.data.component.model.CwBizDefinedRelationAttribute;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwBizDefinedRelationAttributeMapper extends BaseMapper<CwBizDefinedRelationAttribute> {
    int updateByPrimaryKeyWithBLOBs(CwBizDefinedRelationAttribute record);

}