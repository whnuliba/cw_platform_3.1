package com.chr.base;

import com.chr.common.Request;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * ClassName BaseController
 * Description
 * Create by 王浩
 * Date 2021/4/5 13:19
 */
public abstract class BaseLongController<IService extends BaseLongService,Model> {
    protected abstract IService service();
    @PostMapping(UrlConstant.Route.ROUTE_ADD)
    public ResponseEntity add(@RequestBody Request<Model> data){
        return ResponseEntity.success(service().save(data.getData()));
    }
    @PostMapping(UrlConstant.Route.ROUTE_EDIT)
    public ResponseEntity edit(@RequestBody Request<Model> data){
        return ResponseEntity.success(service().edit(data.getData()));
    }
    @PostMapping(UrlConstant.Route.ROUTE_DEL)
    public ResponseEntity del(@RequestBody Request<Long> data){
        return ResponseEntity.success(service().del(data.getData()));
    }
    @PostMapping(UrlConstant.Route.ROUTE_LIST)
    public ResponseEntity<Page> list(@RequestBody Page<Model> data){
        return ResponseEntity.success(service().getPages(data));
    }
}
