package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwDataComponentAttribute;
import com.cw.data.component.service.CwDataComponentAttributeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDataComponentAttributeController
 * @Date: Create in 11:23 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("data-comp-attr")
public class CwDataComponentAttributeController extends ComponentBaseController<CwDataComponentAttributeService, CwDataComponentAttribute> {
    @Autowired
    private CwDataComponentAttributeService cwDataComponentAttributeService;
    @Override
    protected CwDataComponentAttributeService service() {
        return cwDataComponentAttributeService;
    }
}
