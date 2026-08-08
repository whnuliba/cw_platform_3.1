package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwDynTableDatabase;
import com.cw.data.component.service.CwDynTableDatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDynTableDatabaseController
 * @Date: Create in 13:08 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("dyn-database")
public class CwDynTableDatabaseController extends ComponentBaseController<CwDynTableDatabaseService, CwDynTableDatabase> {
    @Autowired
    private CwDynTableDatabaseService cwDynTableDatabaseService;
    @Override
    protected CwDynTableDatabaseService service() {
        return cwDynTableDatabaseService;
    }
}
