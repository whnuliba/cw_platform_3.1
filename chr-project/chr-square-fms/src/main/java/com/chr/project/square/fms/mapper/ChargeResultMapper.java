package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.ChargeResultDto;
import com.chr.project.square.fms.entity.ChargeResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ChargeResultMapper extends BaseLongMapper<ChargeResult> {
    int insertBatch(List<ChargeResult> list);
    List<ChargeResult> getChargeResult(Page<ChargeResultDto> data);
    int getChargeResultTotal(Page<ChargeResultDto> data);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);

    List<ChargeResult> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
    List<String> selectCellsByCellBarCodes(List<String> list);
}