package com.chr.schedule.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.schedule.entity.TaskEsbScripts;
import com.chr.schedule.service.TaskEsbScriptsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Class TaskEsbController
 * @author: wanghao
 * @Date:2022/9/27 8:18
 * @Version 1.0
 */
@RestController
@RequestMapping("esb")
public class TaskEsbController {
    @Autowired
    private TaskEsbScriptsService taskEsbScriptsService;
    @PostMapping("guest/query-script")
    public ResponseEntity queryScript(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(taskEsbScriptsService.selectScriptByTaskId(data.getData()));
    }
    @PostMapping("save-script")
    public ResponseEntity save(@RequestBody Request<TaskEsbScripts> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(taskEsbScriptsService.save(data.getData()));
    }

    @PostMapping("update-script")
    public ResponseEntity update(@RequestBody Request<TaskEsbScripts> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(taskEsbScriptsService.updateByPrimaryKeySelectiveByTaskId(data.getData()));
    }
}
