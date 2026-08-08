package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.SplitPltApply;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface SplitPltApplyMapper extends BaseLongMapper<SplitPltApply> {
    SplitPltApply selectByTrayNo(String trayNo);
}