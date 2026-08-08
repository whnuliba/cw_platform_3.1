package com.cw.data.component.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.sso.annotation.Anonymous;
import com.cw.base.controller.ComponentBaseController;
import com.cw.base.eo.SqlQuery;
import com.cw.data.component.dto.BizRelationDto;
import com.cw.data.component.model.CwBizDefinedRelation;
import com.cw.data.component.service.CwBizDefinedRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: wanghao
 * @Description: CwBizDefinedRelationController
 * @Date: Create in 18:56 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("biz-define-relax")
public class CwBizDefinedRelationController  extends ComponentBaseController<CwBizDefinedRelationService, CwBizDefinedRelation> {
    @Autowired
    protected CwBizDefinedRelationService cwBizDefinedRelationService;
    @Override
    protected CwBizDefinedRelationService service() {
        return cwBizDefinedRelationService;
    }

    @Anonymous
    @Override
    public ResponseEntity query(Request<SqlQuery> data) {
        return super.query(data);
    }

    @Anonymous
    @Override
    public ResponseEntity queryPage(Page<SqlQuery> data) {
        return super.queryPage(data);
    }

    @Anonymous
    @PostMapping("bizTree")
    public ResponseEntity createRelationTree(){
        return ResponseEntity.success(cwBizDefinedRelationService.createRelationTree());
    }
    @Anonymous
    @PostMapping("sync-page")
    public ResponseEntity createPageView(@RequestBody Request<BizRelationDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        cwBizDefinedRelationService.createPageView(data.getData().getDb(),data.getData().getBizCode(),data.getData().getMenuGroup(),data.getData().getOrgCode());
        return ResponseEntity.success();
    }
    @Anonymous
    @PostMapping("bizTree/model")
    public ResponseEntity queryRelationTreeByBiz(@RequestBody Request<BizRelationDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        String biz = data.getData().getBizType();
        String bizCode  = data.getData().getBizCode();
        if(!StringUtil.isNoneEmpty(biz))
            throw new BussinessException("业务不能为空");
        if(!StringUtil.isNoneEmpty(bizCode))
            throw new BussinessException("业务编码不能为空");
        Result res = cwBizDefinedRelationService.queryRelationTreeByBiz(biz,bizCode);
        if(res.isSuccess())
            return ResponseEntity.success(res.getData());
        return ResponseEntity.error();
    }
}
