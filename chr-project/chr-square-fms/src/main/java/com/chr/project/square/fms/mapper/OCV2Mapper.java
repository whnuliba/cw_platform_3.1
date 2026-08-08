package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OCV2Dto;
import com.chr.project.square.fms.entity.OCV2;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface OCV2Mapper extends BaseLongMapper<OCV2> {
    List<OCV2> getOCV2(Page<OCV2Dto> data);
    int getOCV2Total(Page<OCV2Dto> data);
    int insertBatch(List<OCV2> list);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);

    List<OCV2> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
    List<String> selectCellsByCellBarCodes(List<String> list);
}