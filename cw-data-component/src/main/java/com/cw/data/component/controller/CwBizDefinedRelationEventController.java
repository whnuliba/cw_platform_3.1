package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwBizDefinedRelationEvent;
import com.cw.data.component.service.CwBizDefinedRelationEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwBizDefinedRelationEventController
 * @Date: Create in 18:56 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("biz-define-relax-event")
public class CwBizDefinedRelationEventController  extends ComponentBaseController<CwBizDefinedRelationEventService, CwBizDefinedRelationEvent> {
    @Autowired
    protected CwBizDefinedRelationEventService cwBizDefinedRelationEventService;
    @Override
    protected CwBizDefinedRelationEventService service() {
        return cwBizDefinedRelationEventService;
    }
}
