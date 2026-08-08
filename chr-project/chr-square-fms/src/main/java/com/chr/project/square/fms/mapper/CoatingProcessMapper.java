package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.CoatingProcessDto;
import com.chr.project.square.fms.entity.CoatingProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CoatingProcessMapper extends BaseLongMapper<CoatingProcess> {
    List<CoatingProcess> getCoatingProcess(Page<CoatingProcessDto> data);
    int getCoatingProcessTotal(Page<CoatingProcessDto> data);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);

    List<CoatingProcess> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
}