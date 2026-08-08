package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.SupEleResultDts;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface SupEleResultDtsMapper extends BaseMapper<SupEleResultDts> {
    int insertBatch(List<SupEleResultDts> list);
    List<SupEleResultDts> selectByHedId(Long hedId);
    List<SupEleResultDts> queryArchiveByHedId(List<Long> list);
    int deleteArchiveByHedId(List<Long> list);
}