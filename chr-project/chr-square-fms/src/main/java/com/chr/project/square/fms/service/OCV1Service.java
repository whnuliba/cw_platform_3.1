package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OCV1Dto;
import com.chr.project.square.fms.entity.OCV1;
import com.chr.project.square.fms.pojo.OCV1Po;

import java.util.List;

public interface OCV1Service extends BaseLongService<OCV1> {
    Page<OCV1> getOCV1(Page<OCV1Dto> page);
    int insertBatch(List<OCV1> data);
    List<OCV1Po> findOcv1ByCellBarCodes(List<String> list);
    List<OCV1Po> selectOcv1ForK1ByCellBarCodes(String trayNo,Integer status);

    int handInsertBatch(List<OCV1> data);
}
