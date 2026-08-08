package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.FmsToMesInter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface FmsToMesInterMapper extends BaseMapper<FmsToMesInter> {
    FmsToMesInter selectByResourceKey(String resourceKey);
    int deleteByResourceKey(String resourceKey);
    int recordPostCount(String resourceKey);
    int deleteByCreateTime(@Param("time") String time,@Param("sendState") int sendState);
    List<FmsToMesInter> getAllByBizCode(String bizCode);
    List<FmsToMesInter> getAllErrorNotWireRedis(@Param("type") Integer type, @Param("list") List<Integer> list);
    int reloadPostCount(FmsToMesInter fmsToMesInter);
    int updateSendStateByResourceKey(@Param("sendState") Integer sendState,@Param("id") String id);
}