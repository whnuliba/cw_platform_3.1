package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.HeCheckProcessDto;
import com.chr.project.square.fms.entity.HeCheckProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface HeCheckProcessMapper extends BaseLongMapper<HeCheckProcess> {

    List<HeCheckProcess> getHeCheckProcess(Page<HeCheckProcessDto> data);
    int getHeCheckProcessTotal(Page<HeCheckProcessDto> data);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);
    List<HeCheckProcess> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
}