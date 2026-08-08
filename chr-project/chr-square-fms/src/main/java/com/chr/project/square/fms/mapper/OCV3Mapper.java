package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OCV3Dto;
import com.chr.project.square.fms.entity.OCV3;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface OCV3Mapper extends BaseLongMapper<OCV3> {
    List<OCV3> getOCV3(Page<OCV3Dto> data);
    int getOCV3Total(Page<OCV3Dto> data);
    int insertBatch(List<OCV3> list);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);

    List<OCV3> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
    List<String> selectCellsByCellBarCodes(List<String> list);
}