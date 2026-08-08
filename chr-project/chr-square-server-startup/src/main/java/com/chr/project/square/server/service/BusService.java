package com.chr.project.square.server.service;

import javax.servlet.http.HttpServletRequest;

/**
 * ClassName BusService
 * Description
 * Create by 王浩
 * Date 2021/9/22 13:12
 */
public interface BusService {
    void recordLog(String resourceNo,String jsonData, HttpServletRequest req);
    void recordLog(String resourceNo,String jsonData, String ip);
    void FmsToMesRecord(String resourceNo,String jsonData);
}
