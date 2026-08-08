package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.BomItem;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface BomItemMapper extends BaseMapper<BomItem> {
    int insertBatch(List<BomItem> list);
    List<BomItem> getDataByBomId(String bomId);
}