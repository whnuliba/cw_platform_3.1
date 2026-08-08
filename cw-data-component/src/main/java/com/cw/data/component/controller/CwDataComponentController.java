package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwBaseComponent;
import com.cw.data.component.model.CwDataComponent;
import com.cw.data.component.service.CwBaseComponentService;
import com.cw.data.component.service.CwDataComponentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDataComponentController
 * @Date: Create in 11:01 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("data-comp")
public class CwDataComponentController  extends ComponentBaseController<CwDataComponentService, CwDataComponent> {
    @Autowired
    CwDataComponentService cwDataComponentService;
    @Override
    protected CwDataComponentService service() {
        return cwDataComponentService;
    }
}
