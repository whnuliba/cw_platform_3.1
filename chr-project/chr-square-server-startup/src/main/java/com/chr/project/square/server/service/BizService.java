package com.chr.project.square.server.service;

import com.chr.common.result.Result;
import com.chr.project.square.tomes.pojo.Fms2MesSplitInfoPo;

/**
 * ClassName BizService
 * Description 处理biz下需要扩展的服务
 * Create by 王浩
 * Date 2021/9/25 19:48
 */
public interface BizService {
   Result sendSplitMes(Fms2MesSplitInfoPo fms2MesSplitInfoPo);
}
