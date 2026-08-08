package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.chr.project.square.fms.entity.OrderNoGenerator;

/**
 * @author wanghao
 * @date 2021/8/15 15:38
 * VERSION 1.0
 */
public interface OrderNoGeneratorService  extends BaseService<OrderNoGenerator> {
    Result<String> generatorNo(String clz);
    Result<String> generatorNo(String clz,String pfix,String lockStr);
    Result<String> generatorNo(String clz,String pfix,int seqLen,String lockStr);
}
