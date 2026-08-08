package com.chr.project.square.task.mapper;

import com.chr.project.square.task.entity.HisCapReportView;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HisCapReportViewMapper {
    List<HisCapReportView> getAll();
}