package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.CellDetails;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CellDetailsMapper  extends BaseMapper<CellDetails> {
}