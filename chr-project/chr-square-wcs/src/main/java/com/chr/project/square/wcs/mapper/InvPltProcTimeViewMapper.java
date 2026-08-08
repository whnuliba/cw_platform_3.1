package com.chr.project.square.wcs.mapper;

import com.chr.common.result.Page;
import com.chr.multds.dynamic.DataSource;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface InvPltProcTimeViewMapper {
    @DataSource("c-mes-sqlserver")
    List getPage(Page data);

    @DataSource("c-mes-sqlserver")
    int getTotal(Page data);
}
