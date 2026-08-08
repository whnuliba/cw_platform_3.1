package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.ChargeResultDtsHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ChargeResultDtsHisMapper {
    int deleteByPrimaryKey(String id);
    int insert(ChargeResultDtsHis record);
    int insertSelective(ChargeResultDtsHis record);
    ChargeResultDtsHis selectByPrimaryKey(String id);
    int updateByPrimaryKeySelective(ChargeResultDtsHis record);
    int updateByPrimaryKey(ChargeResultDtsHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<ChargeResultDtsHis> list);
    List<ChargeResultDtsHis> selectByHedId(String hedId);
}