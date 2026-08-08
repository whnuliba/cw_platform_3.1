package com.chr.project.square.task.controller;

import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wanghao
 * @date 2021/6/21 13:13
 * VERSION 1.0
 */
@RestController
@RequestMapping("demo")
public class TaskDemeController {
    @PostMapping("task")
    public ResponseEntity<String> DemoAuth(@RequestBody Request<String> data){
        return ResponseEntity.success(data.getData());
    }
}
