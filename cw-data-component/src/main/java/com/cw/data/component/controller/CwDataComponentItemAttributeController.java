package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwDataComponentItemAttribute;
import com.cw.data.component.service.CwDataComponentItemAttributeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwDataComponentItemAttributeController
 * @Date: Create in 11:57 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("data-comp-item-attr")
public class CwDataComponentItemAttributeController extends ComponentBaseController<CwDataComponentItemAttributeService, CwDataComponentItemAttribute> {
  @Autowired
  private CwDataComponentItemAttributeService cwDataComponentItemAttributeService;

    @Override
    protected CwDataComponentItemAttributeService service() {
        return cwDataComponentItemAttributeService;
    }
}
