package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.entity.SplitPltApplyHis;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface SplitPltApplyHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(SplitPltApplyHis record);

    int insertSelective(SplitPltApplyHis record);

    SplitPltApplyHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(SplitPltApplyHis record);

    int updateByPrimaryKey(SplitPltApplyHis record);
}