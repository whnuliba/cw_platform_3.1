package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.SupEleResultHis;
import com.chr.project.square.fms.his.entity.TwoLiquidProcessHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TwoLiquidProcessHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(TwoLiquidProcessHis record);

    int insertSelective(TwoLiquidProcessHis record);

    TwoLiquidProcessHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(TwoLiquidProcessHis record);

    int updateByPrimaryKey(TwoLiquidProcessHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<TwoLiquidProcessHis> record);
}