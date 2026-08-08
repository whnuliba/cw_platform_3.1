package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.OrderNoGenerator;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface OrderNoGeneratorMapper   extends BaseMapper<OrderNoGenerator> {
     OrderNoGenerator selectByClzAndPrefix(String classification,String prefix);
     int updateIncrease(String id);
}