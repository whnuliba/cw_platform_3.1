package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.CellFlowTrackView;
import com.chr.project.square.fms.entity.ChargeResultDts;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ChargeResultDtsMapper extends BaseMapper<ChargeResultDts> {
    int insertBatch(List<ChargeResultDts> list);
    List<ChargeResultDts> selectByHedId(Long hedId);
    List<ChargeResultDts> queryArchiveByHedId(List<Long> list);
    int deleteArchiveByHedId(List<Long> list);
}