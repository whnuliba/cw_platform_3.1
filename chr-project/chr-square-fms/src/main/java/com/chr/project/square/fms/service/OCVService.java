package com.chr.project.square.fms.service;

import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OCVDto;
import com.chr.project.square.fms.entity.OCV;

import java.util.List;

public interface OCVService {
    int save(OCV record);
    public int edit(OCV record);
    public int del(String tableName,Long id);
    public Page<OCV> getPages(Page<OCVDto> page);
    Page<OCV> getOCV(Page<OCVDto> page);
    int insertBatch(String tableName,List<OCV> data);
    int handInsertBatch(String tableName,List<OCV> data);
}
