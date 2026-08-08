package com.chr.project.square.server.monitor;

import com.chr.common.result.ResponseEntity;
/**
 * ClassName MonitorService
 * Description
 * Create by 王浩
 * Date 2021/9/14 19:34
 */
public interface MonitorService {
    ResponseEntity getDataMonitor(String t);
    ResponseEntity createDataMonitor(Object t);
    ResponseEntity createStateMonitor(Object t);
    ResponseEntity queryStateMonitor(Object t);
}
