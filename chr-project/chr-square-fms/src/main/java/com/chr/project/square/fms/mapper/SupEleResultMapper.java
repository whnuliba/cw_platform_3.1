package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.SupEleResultDto;
import com.chr.project.square.fms.entity.SupEleResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository

public interface SupEleResultMapper extends BaseLongMapper<SupEleResult> {
    List<SupEleResult> getSupEleResult(Page<SupEleResultDto> data);
    int getSupEleResultTotal(Page<SupEleResultDto> data);
    int insertBatch(List<SupEleResult> list);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);
    List<SupEleResult> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
    List<String> selectCellsByCellBarCodes(List<String> list);
}