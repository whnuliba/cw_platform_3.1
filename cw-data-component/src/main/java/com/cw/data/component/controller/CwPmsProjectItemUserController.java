package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwPmsProjectItemUser;
import com.cw.data.component.service.CwPmsProjectItemUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwPmsProjectItemUserController
 * @Date: Create in 9:11 2024/2/22
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("project-item-user")
public class CwPmsProjectItemUserController  extends ComponentBaseController<CwPmsProjectItemUserService, CwPmsProjectItemUser> {
    @Autowired
    private CwPmsProjectItemUserService cwPmsProjectItemUserService;
    @Override
    protected CwPmsProjectItemUserService service() {
        return cwPmsProjectItemUserService;
    }
}
