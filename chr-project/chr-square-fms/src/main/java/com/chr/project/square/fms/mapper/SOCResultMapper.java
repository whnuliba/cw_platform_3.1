package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.SOCResultDto;
import com.chr.project.square.fms.entity.SOCResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface SOCResultMapper extends BaseLongMapper<SOCResult> {
    List<SOCResult> getSOCResult(Page<SOCResultDto> data);
    int getSOCResultTotal(Page<SOCResultDto> data);
    int insertBatch(List<SOCResult> list);
    int updateStatusByCellBarCodes(@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);
}