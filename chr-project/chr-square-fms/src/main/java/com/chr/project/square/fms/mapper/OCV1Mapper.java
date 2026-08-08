package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OCV1Dto;
import com.chr.project.square.fms.entity.OCV1;
import com.chr.project.square.fms.pojo.OCV1Po;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface OCV1Mapper extends BaseLongMapper<OCV1> {
    List<OCV1> getOCV1(Page<OCV1Dto> data);
    int getOCV1Total(Page<OCV1Dto> data);
    int insertBatch(List<OCV1> list);
    List<OCV1Po> findOcv1ByCellBarCodes(List<String> list);
    int updateStatusByCellBarCodes(@Param("status") Integer status,@Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);
    List<OCV1Po> selectOcv1ForK1ByCellBarCodes(String trayNo,Integer status);

    List<OCV1> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
    List<String> selectCellsByCellBarCodes(List<String> list);
}