package com.cw.data.component.controller;

import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.sso.annotation.Anonymous;
import com.cw.base.controller.ComponentBaseController;
import com.cw.data.component.model.CwDynTableMapper;
import com.cw.data.component.service.CwDynTableMapperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @Author: wanghao
 * @Description: CwDynTableMapperController
 * @Date: Create in 8:26 2024/1/5
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("dyn-mapper")
public class CwDynTableMapperController extends ComponentBaseController<CwDynTableMapperService, CwDynTableMapper> {
    @Autowired
    private CwDynTableMapperService cwDynTableMapperService;
    @Override
    protected CwDynTableMapperService service() {
        return cwDynTableMapperService;
    }
    @PostMapping("refreshCache")
    @Anonymous
    public ResponseEntity refreshCache(@RequestBody Request<Map<String,Object>> data){
        cwDynTableMapperService.refreshCache(data.getData());
        return ResponseEntity.success();
    }
}
