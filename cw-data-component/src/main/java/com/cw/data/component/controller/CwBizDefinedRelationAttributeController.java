package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwBizDefinedRelationAttribute;
import com.cw.data.component.service.CwBizDefinedRelationAttributeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwBizDefinedRelationAttributeController
 * @Date: Create in 18:56 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("biz-define-relax-attr")
public class CwBizDefinedRelationAttributeController  extends ComponentBaseController<CwBizDefinedRelationAttributeService, CwBizDefinedRelationAttribute> {
   @Autowired
   protected CwBizDefinedRelationAttributeService cwBizDefinedRelationAttributeService;
    @Override
    protected CwBizDefinedRelationAttributeService service() {
        return cwBizDefinedRelationAttributeService;
    }
}
