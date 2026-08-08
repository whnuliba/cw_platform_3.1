package com.chr.project.square.wcs.mapper;

import com.chr.common.result.Page;
import com.chr.multds.dynamic.DataSource;
import com.chr.project.square.wcs.dto.CarryTaskinfoHisDto;
import com.chr.project.square.wcs.entity.CarryTaskInfoHis;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CarryTaskInfoHisMapper {
    @DataSource("c-mes-sqlserver")
    List<CarryTaskInfoHis> getCarryTaskHisInfo(Page<CarryTaskinfoHisDto> data);
    @DataSource("c-mes-sqlserver")
    int getCarryTaskHisInfoTotal(Page<CarryTaskinfoHisDto> data);
}
