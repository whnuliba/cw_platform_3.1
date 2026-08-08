package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.ProcessInfo;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:19
 * VERSION 1.0
 */
public interface ProcessInfoService extends BaseService<ProcessInfo> {
    List<ProcessInfo> queryAllProcess();
    ProcessInfo selectByProcessCode(String processCode);
    List<ProcessInfo> selectByProcessCodes(List<String> list);
}
