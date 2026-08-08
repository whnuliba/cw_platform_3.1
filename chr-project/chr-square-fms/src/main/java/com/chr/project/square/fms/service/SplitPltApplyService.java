package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.SplitPltApply;

/**
 * ClassName SplitPltApplyService
 * Description
 * Create by 王浩
 * Date 2021/7/2 19:28
 */
public interface SplitPltApplyService  extends BaseLongService<SplitPltApply> {
    SplitPltApply selectByTrayNo(String trayNo);
}
