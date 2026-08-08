package com.chr.project.square.wcs.mapper;

import com.chr.common.result.Page;
import com.chr.multds.dynamic.DataSource;
import com.chr.project.square.wcs.entity.PltProcTimeView;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PltProcTimeViewMapper{
    int insert(PltProcTimeView record);

    int insertSelective(PltProcTimeView record);

    @DataSource("c-mes-sqlserver")
    List getPage(Page data);

    @DataSource("c-mes-sqlserver")
    int getTotal(Page data);
}
