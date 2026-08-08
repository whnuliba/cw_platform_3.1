package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OneLiquidProcessDto;
import com.chr.project.square.fms.entity.OneLiquidProcess;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface OneLiquidProcessMapper extends BaseLongMapper<OneLiquidProcess> {
    List<OneLiquidProcess> getOneLiquidProcess(Page<OneLiquidProcessDto> data);
    int getOneLiquidProcessTotal(Page<OneLiquidProcessDto> data);
}