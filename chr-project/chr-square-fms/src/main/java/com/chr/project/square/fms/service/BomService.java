package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.chr.project.square.fms.entity.BomInfo;

/**
 * @author wanghao
 * @date 2021/8/15 9:33
 * VERSION 1.0
 */
public interface BomService  extends BaseService<BomInfo> {
   Result saveBom(BomInfo bomInfo);
}
