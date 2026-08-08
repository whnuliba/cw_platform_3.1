package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.FmsSubmitWorkToSap;

import java.util.List;

public interface FmsSubmitWorkToSapService  extends BaseLongService<FmsSubmitWorkToSap> {
    int insertBatch(List<FmsSubmitWorkToSap> data);
    List<FmsSubmitWorkToSap> selectBySubState(String orderNo,Integer subState);
    List<String> selectOrderNo(Integer subState);
    int updateSubByCells(Integer subState,List<String> list);
    int updateStatusByCells(Integer status,String message,List<String> list);
    int deleteByCreateTime(String time);
}
