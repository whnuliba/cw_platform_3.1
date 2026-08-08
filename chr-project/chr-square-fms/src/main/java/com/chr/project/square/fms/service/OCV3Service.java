package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OCV3Dto;
import com.chr.project.square.fms.entity.OCV3;

import java.util.List;

public interface OCV3Service extends BaseLongService<OCV3> {
     Page<OCV3> getOCV3(Page<OCV3Dto> page);
    int insertBatch(List<OCV3> data);
    int handInsertBatch(List<OCV3> data);
}
