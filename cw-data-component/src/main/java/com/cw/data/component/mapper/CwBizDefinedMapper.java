package com.cw.data.component.mapper;

import com.chr.base.BaseMapper;
import com.cw.data.component.model.CwBizDefined;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwBizDefinedMapper extends BaseMapper<CwBizDefined> {
    int updateByPrimaryKeyWithBLOBs(CwBizDefined record);

}