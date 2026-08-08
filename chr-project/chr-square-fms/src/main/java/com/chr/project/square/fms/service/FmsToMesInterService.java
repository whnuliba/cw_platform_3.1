package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.FmsToMesInter;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * ClassName FmsToMesInterService
 * Description
 * Create by 王浩
 * Date 2021/9/23 16:51
 */
public interface FmsToMesInterService extends BaseService<FmsToMesInter> {
    FmsToMesInter selectByResourceKey(String resourceKey);
    int deleteByResourceKey(String resourceKey);
    int recordPostCount(String resourceKey);
    List<FmsToMesInter> getAllByBizCode(String bizCode);
    List<FmsToMesInter> getAllErrorNotWireRedis(Integer type, List<Integer> sendState);
    int reloadPostCount(FmsToMesInter fmsToMesInter);
    int updateSendStateByResourceKey(Integer sendState,String id);
    int deleteByCreateTime(String time, int sendState);
}
