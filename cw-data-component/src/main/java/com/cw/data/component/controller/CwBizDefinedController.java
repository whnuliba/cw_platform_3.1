package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwBizDefined;
import com.cw.data.component.service.CwBizDefinedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwBizDefinedController
 * @Date: Create in 18:55 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("biz-define")
public class CwBizDefinedController extends ComponentBaseController<CwBizDefinedService, CwBizDefined> {
    @Autowired
    private CwBizDefinedService cwBizDefinedService;
    @Override
    protected CwBizDefinedService service() {
        return cwBizDefinedService;
    }
}
