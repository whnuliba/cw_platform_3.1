package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.entity.CellFlowMapping;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CellFlowMappingMapper {
    int deleteByPrimaryKey(CellFlowMapping key);

    int insert(CellFlowMapping record);

    int insertSelective(CellFlowMapping record);

    CellFlowMapping selectByPrimaryKey(CellFlowMapping key);

    int updateByPrimaryKeySelective(CellFlowMapping record);

    int updateByPrimaryKey(CellFlowMapping record);

    CellFlowMapping selectByExtOrCellId(@Param("cellId") Long cellId, @Param("extId") Long extId);
}