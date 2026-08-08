package com.chr.project.square.fms.his.mapper;

import com.chr.project.square.fms.his.entity.CellUploadHis;
import com.chr.project.square.fms.his.entity.ChargeResultHis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CellUploadHisMapper {
    int deleteByPrimaryKey(String id);

    int insert(CellUploadHis record);

    int insertSelective(CellUploadHis record);

    CellUploadHis selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(CellUploadHis record);

    int updateByPrimaryKey(CellUploadHis record);
    int insertBatch(@Param("tbSuffix") String tbSuffix, @Param("list") List<CellUploadHis> list);
}