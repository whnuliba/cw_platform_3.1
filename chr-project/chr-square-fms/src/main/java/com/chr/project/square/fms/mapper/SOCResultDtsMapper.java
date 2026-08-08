package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.SOCResultDts;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface SOCResultDtsMapper extends BaseMapper<SOCResultDts> {
    int insertBatch(List<SOCResultDts> list);
    List<SOCResultDts> selectByHedId(Long hedId);
}