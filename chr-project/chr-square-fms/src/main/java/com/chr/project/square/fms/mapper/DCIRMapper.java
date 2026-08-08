package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.DCIRDto;
import com.chr.project.square.fms.entity.DCIR;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface DCIRMapper extends BaseLongMapper<DCIR> {
    List<DCIR> getDCIR(Page<DCIRDto> data);
    int getDCIRTotal(Page<DCIRDto> data);
    int insertBatch(List<DCIR> list);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);

    List<DCIR> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);

    List<String> selectCellsByCellBarCodes(List<String> list);
}