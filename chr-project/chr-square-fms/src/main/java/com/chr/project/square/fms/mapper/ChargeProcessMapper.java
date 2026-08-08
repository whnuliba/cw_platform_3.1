package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.ChargeProcessDto;
import com.chr.project.square.fms.entity.ChargeProcess;
import com.chr.project.square.fms.entity.CoatingProcess;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ChargeProcessMapper extends BaseMapper<ChargeProcess> {

    List<ChargeProcess> getChargeProcess(Page<ChargeProcessDto> data);
    int getChargeProcessTotal(Page<ChargeProcessDto> data);
}