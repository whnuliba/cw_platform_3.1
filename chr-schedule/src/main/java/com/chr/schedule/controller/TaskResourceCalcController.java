package com.chr.schedule.controller;

import com.chr.base.BaseController;
import com.chr.common.CurrentUserHolder;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.schedule.dto.CalcDto;
import com.chr.schedule.entity.TaskResourceCalc;
import com.chr.schedule.service.TaskResourceCalcService;
import com.chr.sso.annotation.Anonymous;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TaskResourceCalcController
 * 2022/11/3 16:30
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@RestController
@RequestMapping("calc")
public class TaskResourceCalcController extends BaseController<TaskResourceCalcService,TaskResourceCalc> {
    @Autowired
    private TaskResourceCalcService taskResourceCalcService;
    @Override
    protected TaskResourceCalcService service() {
        return taskResourceCalcService;
    }

    @PostMapping("card")
    @Anonymous
    public ResponseEntity<Page> card(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(service().selectById(data.getData()));
    }

    @PostMapping("selfItems")
    @Anonymous
    public ResponseEntity selfItems(@RequestBody Request<CalcDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(service().selectByCreateUser(data.getData().getViewType(),data.getData().getCreateUser(),data.getData().getStatus()));
    }
    @Anonymous
    @PostMapping("userItems")
    public ResponseEntity userItems(@RequestBody Request<CalcDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Object user = CurrentUserHolder.getCurrentUser();
        if(user==null)
            throw new BussinessException("当前用户未登录");
        return ResponseEntity.success(service().selectByCreateUser(data.getData().getViewType(),user.toString(),data.getData().getStatus()));
    }
}
