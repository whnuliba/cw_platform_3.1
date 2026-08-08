package com.cw.data.component.controller;

import com.chr.common.result.ResponseEntity;
import com.chr.sso.annotation.Anonymous;
import com.cw.base.eo.MySqlType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: ConstantController
 * @Date: Create in 16:25 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("dyn-type")
public class ConstantController {
    @PostMapping("types")
    @Anonymous
    public ResponseEntity type(){
       return ResponseEntity.success(MySqlType.getNames());
    }
}
