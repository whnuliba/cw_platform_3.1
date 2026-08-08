package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OCV2Dto;
import com.chr.project.square.fms.entity.OCV2;

import java.util.List;

public interface OCV2Service extends BaseLongService<OCV2> {
     Page<OCV2> getOCV2(Page<OCV2Dto> page);
    int insertBatch(List<OCV2> data);
    int handInsertBatch(List<OCV2> data);
}
