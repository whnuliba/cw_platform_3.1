package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.LineInfo;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/29 9:52
 * VERSION 1.0
 */
public interface LineInfoService  extends BaseLongService<LineInfo> {
    List<LineInfo> queryAll();
    LineInfo selectByLineNo(String lineNo);
}
