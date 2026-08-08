package com.chr.schedule.service;

import com.chr.base.BaseService;
import com.chr.schedule.entity.ConstantCode;

import java.util.List;

/**
 * @Class ConstantCodeService
 * @author: wanghao
 * @Date:2022/3/10 19:06
 * @Version 1.0
 */
public interface ConstantCodeService extends BaseService<ConstantCode> {
    ConstantCode selectByBizTypeAndBizCode(String bizType,String bizCode);
    List<ConstantCode> selectByBizType(String bizType);
}
