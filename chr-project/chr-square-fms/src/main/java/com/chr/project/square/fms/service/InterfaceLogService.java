package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.InterfaceLog;

/**
 * ClassName InterfaceLogService
 * Description
 * Create by 王浩
 * Date 2021/9/22 10:25
 */
public interface InterfaceLogService  extends BaseLongService<InterfaceLog> {
    int deleteByCreateTime(String time);
}
