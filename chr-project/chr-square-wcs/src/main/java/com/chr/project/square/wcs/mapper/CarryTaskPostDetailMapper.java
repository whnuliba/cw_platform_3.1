package com.chr.project.square.wcs.mapper;

import com.chr.multds.dynamic.DataSource;
import com.chr.project.square.wcs.entity.CarryTaskPostDetail;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CarryTaskPostDetailMapper {

    @DataSource("c-mes-sqlserver")
    List<CarryTaskPostDetail> selectByTaskGroupId(String groupId);
}
