package com.chr.schedule.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.schedule.entity.ConstantCode;
import com.chr.schedule.entity.ConstantCodeDto;
import com.chr.schedule.service.ConstantCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
/**
 * @Class ConstantCodeController
 * @author: wanghao
 * @Date:2022/3/10 19:08
 * @Version 1.0
 */
@RestController
@RequestMapping("codes")
public class ConstantCodeController  extends BaseController<ConstantCodeService, ConstantCode> {
    @Autowired
    private ConstantCodeService constantCodeService;
    @Override
    protected ConstantCodeService service() {
        return constantCodeService;
    }
    @Override
    @PostMapping("guest/list")
    public ResponseEntity<Page> list(@RequestBody Page<ConstantCode> data) {
        return super.list(data);
    }
    @PostMapping("guest/get-code")
    public ResponseEntity selectByBizTypeAndBizCode(@RequestBody Request<ConstantCodeDto> data){
        if(!Request.isRequest(data)
        || !StringUtil.isNoneEmpty(data.getData().getBizType())
        || !StringUtil.isNoneEmpty(data.getData().getBizCode())){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }

        return ResponseEntity.success(constantCodeService.selectByBizTypeAndBizCode(data.getData().getBizType(),data.getData().getBizCode()));
    }
    @PostMapping("guest/get-type-code")
    public ResponseEntity selectByBizType(@RequestBody Request<String> data){
        if(!Request.isRequest(data) || !StringUtil.isNoneEmpty(data.getData())){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(constantCodeService.selectByBizType(data.getData()));
    }
}
