package com.chr.project.square.wcs.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.wcs.entity.InvPltProcTimeView;
import com.chr.project.square.wcs.entity.PltProcTimeView;

public interface PltProcTimeViewService {
    Page<InvPltProcTimeView> getPages(Page<InvPltProcTimeView> page);
}
