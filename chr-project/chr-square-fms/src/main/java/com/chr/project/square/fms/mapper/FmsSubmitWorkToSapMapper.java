package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.FmsSubmitWorkToSap;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface FmsSubmitWorkToSapMapper  extends BaseLongMapper<FmsSubmitWorkToSap> {
    int insertBatch(List<FmsSubmitWorkToSap> list);
    List<FmsSubmitWorkToSap> selectBySubState(String orderNo,Integer subState);
    List<String> selectOrderNo(Integer subState);
    int updateSubByCells(@Param("subState") Integer subState,@Param("list") List<String> list);
    int updateStatusByCells(@Param("status") Integer status,@Param("message")String message,@Param("list") List<String> list);
    int deleteByCreateTime(String time);
}