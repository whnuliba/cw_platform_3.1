package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwDataComponentSubItem;
import com.cw.data.component.service.CwDataComponentSubItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDataComponentSubItemController
 * @Date: Create in 11:57 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("data-comp-sub-item")
public class CwDataComponentSubItemController extends ComponentBaseController<CwDataComponentSubItemService, CwDataComponentSubItem> {
    @Autowired
    private CwDataComponentSubItemService cwDataComponentSubItemService;
    @Override
    protected CwDataComponentSubItemService service() {
        return cwDataComponentSubItemService;
    }
}
