package com.chr.project.square.wcs.mapper;

import com.chr.multds.dynamic.DataSource;
import com.chr.project.square.wcs.entity.InvBarcodeView;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface InvBarcodeViewMapper {

    @DataSource("c-mes-sqlserver")
    int insert(InvBarcodeView record);

    @DataSource("c-mes-sqlserver")
    int insertSelective(InvBarcodeView record);

    @DataSource("c-mes-sqlserver")
    List<InvBarcodeView> getHomePieData();
}
