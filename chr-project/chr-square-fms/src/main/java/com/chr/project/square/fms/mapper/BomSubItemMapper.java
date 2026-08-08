package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.BomSubItem;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface BomSubItemMapper extends BaseMapper<BomSubItem> {
    int insertBatch(List<BomSubItem> list);

    List<BomSubItem> getDataByBomItemId(String bomItemId);
}