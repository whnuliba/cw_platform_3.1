package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.PointsForResultDto;
import com.chr.project.square.fms.entity.ChargeResult;
import com.chr.project.square.fms.entity.PointsForResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface PointsForResultMapper extends BaseLongMapper<PointsForResult> {
    List<PointsForResult> getPointsForResult(Page<PointsForResultDto> data);
    int getPointsForResultTotal(Page<PointsForResultDto> data);
    int insertBatch(List<PointsForResult> list);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);
    List<PointsForResult> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
    List<String> selectCellsByCellBarCodes(List<String> list);

}