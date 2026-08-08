package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.PointsForResultDts;
import com.chr.project.square.fms.entity.SOCResultDts;
import com.chr.project.square.fms.entity.SupEleResultDts;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface PointsForResultDtsMapper extends BaseMapper<PointsForResultDts> {
//    int deleteByPrimaryKey(String id);
//
//    int insert(PointsForResultDts record);
//
//    int insertSelective(PointsForResultDts record);
//
//    PointsForResultDts selectByPrimaryKey(String id);
//
//    int updateByPrimaryKeySelective(PointsForResultDts record);
//
//    int updateByPrimaryKey(PointsForResultDts record);
    int insertBatch(List<PointsForResultDts> list);
    List<PointsForResultDts> selectByHedId(Long hedId);
    List<PointsForResultDts> queryArchiveByHedId(List<Long> list);
    int deleteArchiveByHedId(List<Long> list);
}