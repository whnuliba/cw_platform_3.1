package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwDynTableColumn;
import com.cw.data.component.service.CwDynTableColumnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDynTableColumnController
 * @Date: Create in 12:51 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("dyn-column")
public class CwDynTableColumnController extends ComponentBaseController<CwDynTableColumnService, CwDynTableColumn> {
    @Autowired
    private CwDynTableColumnService cwDynTableColumnService;
    @Override
    protected CwDynTableColumnService service() {
        return cwDynTableColumnService;
    }
}
