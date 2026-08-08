package com.chr.project.square.wcs.mapper;

import com.chr.multds.dynamic.DataSource;
import com.chr.project.square.wcs.entity.CarryTaskPostDetailHis;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CarryTaskPostDetailHisMapper {

    @DataSource("c-mes-sqlserver")
    List<CarryTaskPostDetailHis> selectByTaskGroupId(String groupId);
}
