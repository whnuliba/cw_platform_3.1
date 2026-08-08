package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwBaseComponent;
import com.cw.data.component.service.CwBaseComponentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
/**
 * @Author: wanghao
 * @Description: CwBaseComponentController
 * @Date: Create in 16:49 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("data-base")
public class CwBaseComponentController extends ComponentBaseController<CwBaseComponentService, CwBaseComponent> {
    @Autowired
    protected CwBaseComponentService cwBaseComponentService;
    @Override
    protected CwBaseComponentService service() {
        return cwBaseComponentService;
    }
}
