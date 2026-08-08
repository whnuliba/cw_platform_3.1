package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.CancelCellFilterInfo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CancelCellFilterInfoMapper  extends BaseMapper<CancelCellFilterInfo> {
    int batchInsert(List<CancelCellFilterInfo> list);
}