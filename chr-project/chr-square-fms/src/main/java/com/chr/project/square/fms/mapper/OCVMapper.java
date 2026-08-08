package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OCV2Dto;
import com.chr.project.square.fms.dto.OCVDto;
import com.chr.project.square.fms.entity.OCV;
import com.chr.project.square.fms.entity.OCV2;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface OCVMapper {
    List<OCV> getPage(Page<OCV> data);
    int getTotal(Page<OCV> data);
    int updateByPrimaryKeySelective(OCV record);
    int deleteByPrimaryKey(String tableName,Long id);
    int insert(OCV record);
    int insertSelective(OCV record);
    OCV selectByPrimaryKey(String tableName,Long id);
    int updateByPrimaryKey(OCV record);
    List<OCV> getOCV(Page<OCVDto> data);
    int getOCVTotal(Page<OCVDto> data);
    int insertBatch(String tableName, List<OCV> list);
    int updateStatusByCellBarCodes(@Param("tableName") String tableName,@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(String tableName,List<String> list);
    List<OCV> queryArchiveByCellBarCodes(String tableName,List<String> list);
    int deleteArchiveByCellBarCodes(String tableName,List<String> list);
    List<String> selectCellsByCellBarCodes(String tableName,List<String> list);
}
