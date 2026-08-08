package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.entity.ProductionCellDetailsView;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface ProductionCellDetailsViewMapper {
    int deleteByPrimaryKey(String id);

    int insert(ProductionCellDetailsView record);

    int insertSelective(ProductionCellDetailsView record);

    ProductionCellDetailsView selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(ProductionCellDetailsView record);

    int updateByPrimaryKey(ProductionCellDetailsView record);
}