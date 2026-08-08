package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwDataComponentItem;
import com.cw.data.component.service.CwDataComponentItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDataComponentItemController
 * @Date: Create in 11:22 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("data-comp-item")
public class CwDataComponentItemController   extends ComponentBaseController<CwDataComponentItemService, CwDataComponentItem> {
    @Autowired
    private CwDataComponentItemService cwDataComponentItemService;
    @Override
    protected CwDataComponentItemService service() {
        return cwDataComponentItemService;
    }
}
