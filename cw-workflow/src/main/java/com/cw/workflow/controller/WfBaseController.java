package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseService;
import com.chr.base.UrlConstant;
import com.chr.common.CurrentFactoryHolder;
import com.chr.common.StringUtil;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.sso.annotation.Anonymous;
import com.chr.sso.entity.UserInfo;
import com.chr.sso.utils.SSOUtils;
import com.cw.workflow.model.NativeBaseModel;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @Author: wanghao
 * @Description: WfBaseController
 * @Date: Create in 12:57 2023/11/1
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public abstract class WfBaseController<T extends BaseService,E extends NativeBaseModel> extends BaseController<T,E> {
    @Anonymous
    @PostMapping("items")
    public ResponseEntity<Page> items(@RequestBody Page<E> data){
        Object fcObj = CurrentFactoryHolder.getCurrentFactory();
        if(fcObj!=null && StringUtil.isNoneEmpty(fcObj.toString())){
            data.getRequestData().setFactoryNo(fcObj.toString());
        }
        return ResponseEntity.success(service().getPages(data));
    }
}
