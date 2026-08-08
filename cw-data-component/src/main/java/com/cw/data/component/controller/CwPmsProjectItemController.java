package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwPmsProjectItem;
import com.cw.data.component.service.CwPmsProjectItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwPmsProjectItemController
 * @Date: Create in 9:10 2024/2/22
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("project-item")
public class CwPmsProjectItemController  extends ComponentBaseController<CwPmsProjectItemService, CwPmsProjectItem> {
    @Autowired
    private CwPmsProjectItemService cwPmsProjectItemService;
    @Override
    protected CwPmsProjectItemService service() {
        return cwPmsProjectItemService;
    }
}
