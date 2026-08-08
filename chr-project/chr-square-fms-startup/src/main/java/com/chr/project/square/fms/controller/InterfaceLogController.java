package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.project.square.fms.entity.InterfaceLog;
import com.chr.project.square.fms.service.InterfaceLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * ClassName InterfaceLogController
 * Description
 * Create by 王浩
 * Date 2021/9/22 10:33
 */
@RestController
@RequestMapping("log")
public class InterfaceLogController extends BaseLongController<InterfaceLogService, InterfaceLog> {
    @Autowired
    private InterfaceLogService logService;
    @Override
    protected InterfaceLogService service() {
        return logService;
    }
}
