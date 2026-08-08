package com.cw.workflow.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.cw.workflow.model.CwSeqNoGenerator;

/**
 * @Class MdmSeqNoGeneratorService
 * @author: wanghao
 * @Date:2022/6/21 15:30
 * @Version 1.0
 */
public interface CwSeqNoGeneratorService extends BaseService<CwSeqNoGenerator> {
    Result<String> generatorNo(String clz);
    Result<String> generatorNo(String clz,String pfix,String lockStr);
    Result<String> generatorNo(String clz,String pfix,int seqLen,String lockStr);
}
