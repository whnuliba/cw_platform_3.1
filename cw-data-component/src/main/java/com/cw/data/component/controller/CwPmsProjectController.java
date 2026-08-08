package com.cw.data.component.controller;

import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwBizDefined;
import com.cw.data.component.model.CwPmsProject;
import com.cw.data.component.service.CwBizDefinedService;
import com.cw.data.component.service.CwPmsProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwPmsProjectController
 * @Date: Create in 9:10 2024/2/22
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("project")
public class CwPmsProjectController  extends ComponentBaseController<CwPmsProjectService, CwPmsProject> {
    @Autowired
    private CwPmsProjectService cwPmsProjectService;
    @Override
    protected CwPmsProjectService service() {
        return cwPmsProjectService;
    }
}
