package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.project.square.fms.dto.TrayCellDto;
import com.chr.project.square.fms.entity.TrayOrToolInfo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface TrayOrToolInfoMapper extends BaseLongMapper<TrayOrToolInfo> {
    TrayOrToolInfo selectByTrayNo(String trayNo);
    List<TrayOrToolInfo> queryByBatchTrayNo(List<String> trayNos);
}