package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.base.model.ComponentBaseEntity;
import com.cw.base.service.BaseComponentService;
import com.cw.data.component.model.CwDataComponentItem;
import com.cw.data.component.service.CwDataComponentItemService;

/**
 * @Author: wanghao
 * @Description: TaskCommonController
 * @Date: Create in 15:55 2024/1/4
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class CwCommonController   extends ComponentBaseController<BaseComponentService, ComponentBaseEntity> {

    @Override
    protected BaseComponentService service() {
        return null;
    }
}
