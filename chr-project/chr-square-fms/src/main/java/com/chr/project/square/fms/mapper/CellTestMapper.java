package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.CellTest;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CellTestMapper extends BaseMapper<CellTest> {
}