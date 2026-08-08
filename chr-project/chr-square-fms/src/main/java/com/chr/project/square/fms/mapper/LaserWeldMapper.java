package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.LaserWeldDto;
import com.chr.project.square.fms.entity.LaserWeld;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Mapper
@Repository
public interface LaserWeldMapper extends BaseLongMapper<LaserWeld> {
    List<LaserWeld> getLaserWeld(Page<LaserWeldDto> data);
    int getLaserWeldTotal(Page<LaserWeldDto> data);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);

    List<LaserWeld> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
}