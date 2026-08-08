package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.TwoLiquidProcessDto;
import com.chr.project.square.fms.entity.TwoLiquidProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface TwoLiquidProcessMapper extends BaseLongMapper<TwoLiquidProcess> {
    List<TwoLiquidProcess> getTwoLiquidProcess(Page<TwoLiquidProcessDto> data);
    int getTwoLiquidProcessTotal(Page<TwoLiquidProcessDto> data);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);
    List<TwoLiquidProcess> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
}