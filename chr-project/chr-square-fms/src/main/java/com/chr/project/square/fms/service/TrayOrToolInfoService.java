package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.project.square.fms.entity.TrayOrToolInfo;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/25 12:44
 * VERSION 1.0
 */
public interface TrayOrToolInfoService extends BaseLongService<TrayOrToolInfo> {
    TrayOrToolInfo selectByTrayNo(String trayNo);
    List<TrayOrToolInfo> queryByBatchTrayNo(List<String> trayNos);
}
