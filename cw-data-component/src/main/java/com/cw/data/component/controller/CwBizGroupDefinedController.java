package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwBizGroupDefined;
import com.cw.data.component.service.CwBizGroupDefinedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwBizGroupDefinedController
 * @Date: Create in 18:56 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("biz-group-define")
public class CwBizGroupDefinedController  extends ComponentBaseController<CwBizGroupDefinedService, CwBizGroupDefined> {
    @Autowired
    protected CwBizGroupDefinedService cwBizGroupDefinedService;
    @Override
    protected CwBizGroupDefinedService service() {
        return cwBizGroupDefinedService;
    }
}
