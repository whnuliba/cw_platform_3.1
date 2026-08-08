package com.chr.project.square.wcs.mapper;

import com.chr.common.result.Page;
import com.chr.multds.dynamic.DataSource;
import com.chr.project.square.wcs.dto.CarryTaskInfoDto;
import com.chr.project.square.wcs.entity.CarryTaskInfo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CarryTaskInfoMapper {
    @DataSource("c-mes-sqlserver")
    List<CarryTaskInfo> getCarryTaskInfo(Page<CarryTaskInfoDto> data);
    @DataSource("c-mes-sqlserver")
    int getCarryTaskInfoTotal(Page<CarryTaskInfoDto> data);
}
