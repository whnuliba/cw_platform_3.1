package com.chr.schedule.controller;

import com.chr.base.BaseController;
import com.chr.base.UrlConstant;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.schedule.entity.ScheduleJob;
import com.chr.schedule.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.util.Date;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/24 8:33
 * VERSION 1.0
 */
@RestController
@RequestMapping("schedule")
public class ScheduleController extends BaseController<ScheduleService, ScheduleJob> {
    @Autowired
    private ScheduleService scheduleService;
    @Override
    protected ScheduleService service() {
        return scheduleService;
    }

    /**
     * 暂停任务
     * @param data
     * @return
     */
    @PostMapping("pauseJob")
    public ResponseEntity<String> pauseJob(@RequestBody Request<String> data) {
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAM_EMPTY);
        scheduleService.pauseJob(data.getData());
        return ResponseEntity.success();
    }

    @PostMapping("pauseJobs")
    public ResponseEntity<String> pauseJobs(@RequestBody Request<List<String>> data) {
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAM_EMPTY);
        data.getData().forEach(c->{
            scheduleService.pauseJob(c);
        });
        return ResponseEntity.success();
    }

    /**
     * 恢复任务
     * @param data
     * @return
     */
    @PostMapping("resumeJob")
    public ResponseEntity<String> resumeJob(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAM_EMPTY);
        scheduleService.resumeJob(data.getData());
        return ResponseEntity.success();
    }

    @PostMapping("resumeJobs")
    public ResponseEntity<String> resumeJobs(@RequestBody Request<List<String>> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAM_EMPTY);
        data.getData().forEach(c->{
            scheduleService.resumeJob(c);
        });
        return ResponseEntity.success();
    }

    /**
     * 删除任务
     * @param data
     * @return
     */
    @PostMapping("deleteJob")
    public ResponseEntity<Boolean> deleteJob(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAM_EMPTY);
        return ResponseEntity.success(scheduleService.deleteJob(data.getData()));
    }

    /**
     * 创建任务
     * @param data
     * @return
     */
    @PostMapping("createJob")
    public ResponseEntity<String> createJob(@RequestBody Request<ScheduleJob> data) {
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAM_EMPTY);
        return ResponseEntity.success(scheduleService.createJob(data.getData()));
    }

    /**
     * 启动任务
     * @param data
     * @return
     */
    @PostMapping("start")
    public ResponseEntity<Date> start(@RequestBody Request<String> data) {
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAM_EMPTY);
            return ResponseEntity.success(scheduleService.start(data.getData()));
    }


    /**
     * 启动任务
     * @param data
     * @return
     */
    @PostMapping("starts")
    public ResponseEntity<Date> starts(@RequestBody Request<List<String>> data) {
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAM_EMPTY);
        data.getData().forEach(c->{
            scheduleService.start(c);
        });
        return ResponseEntity.success("OK");
    }

    @PostMapping("getall")
    public ResponseEntity<Page> getPages(@RequestBody Page<ScheduleJob> data){
        return ResponseEntity.success(scheduleService.getPages(data));
    }

    @PostMapping("guest/query")
    public ResponseEntity<Page> getEsbPages(@RequestBody Page<ScheduleJob> data){
        return ResponseEntity.success(scheduleService.getPages(data));
    }

    @PostMapping("updateCronJobClass")
    public ResponseEntity<Integer> updateCronAndJobClass(@RequestBody Request<ScheduleJob> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(scheduleService.updateCronAndJobClass(data.getData()));
    }
}
