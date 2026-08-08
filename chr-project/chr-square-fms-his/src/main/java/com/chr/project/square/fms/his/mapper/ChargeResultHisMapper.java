package com.chr.project.square.fms.his.mapper;

import com.chr.common.result.Page;
import com.chr.project.square.fms.his.entity.ChargeResultHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ChargeResultHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(ChargeResultHis record);

    int insertSelective(ChargeResultHis record);

    ChargeResultHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(ChargeResultHis record);

    int updateByPrimaryKey(ChargeResultHis record);

    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list")List<ChargeResultHis> list);
    List<ChargeResultHis> getChargeResult(Page<ChargeResultHis> data);
    int getChargeResultTotal(Page<ChargeResultHis> data);
}