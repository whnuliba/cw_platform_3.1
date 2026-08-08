package com.chr.schedule.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.schedule.dto.ReportMetaBizCodeDto;
import com.chr.schedule.entity.PageMeta;
import com.chr.schedule.service.PageMetaService;
import com.chr.sso.annotation.Anonymous;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Class PageMetaController
 * @author: wanghao
 * @Date:2022/4/24 10:39
 * @Version 1.0
 */
@RestController
@RequestMapping("page-conf")
public class PageMetaController extends BaseController<PageMetaService, PageMeta> {
    @Autowired
    private PageMetaService pageMetaService;
    @Override
    protected PageMetaService service() {
        return pageMetaService;
    }
    @Anonymous
    @PostMapping("guest/list")
    public ResponseEntity<Page> list(@RequestBody Page<PageMeta> data){
        return ResponseEntity.success(service().getPages(data));
    }
    @PostMapping("save-script")
    public ResponseEntity updateScript(@RequestBody Request<PageMeta> data){
        if(!Request.isRequest(data)){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(pageMetaService.updateScript(data.getData().getScripts(),data.getData().getId()));
    }
    @Anonymous
    @PostMapping("guest/query-script")
    public ResponseEntity getScriptById( @RequestBody Request<String> data){
        if(!Request.isRequest(data)){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(pageMetaService.getScriptById(data.getData()));
    }
    @Anonymous
    @PostMapping("query-pages-type")
    public ResponseEntity getPageByBizType(@RequestBody Request<String> data){
        if(!Request.isRequest(data)){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(pageMetaService.queryByBizType(data.getData()));
    }
    @Anonymous
    @PostMapping("guest/biz-type-code")
    public ResponseEntity getScriptByCode(@RequestBody Request<ReportMetaBizCodeDto> data){
        if(!Request.isRequest(data)){
            throw  new BussinessException(ErrorCode.PARAMETER_NULL);
        }
        if(!StringUtil.isNoneEmpty(data.getData().getBizCode()) || !StringUtil.isNoneEmpty(data.getData().getBizType())){
            throw  new BussinessException(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(pageMetaService.queryByBizTypeAndCode(data.getData().getBizType(),data.getData().getBizCode()));
    }
    @Anonymous
    @PostMapping("guest/get-script")
    public ResponseEntity getScript(@RequestBody Request<ReportMetaBizCodeDto> data){
        if(!Request.isRequest(data)){
            throw  new BussinessException(ErrorCode.PARAMETER_NULL);
        }
        if(!StringUtil.isNoneEmpty(data.getData().getBizCode()) || !StringUtil.isNoneEmpty(data.getData().getBizType())){
            throw  new BussinessException(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(pageMetaService.getScript(data.getData().getBizType(),data.getData().getBizCode()));
    }
}
