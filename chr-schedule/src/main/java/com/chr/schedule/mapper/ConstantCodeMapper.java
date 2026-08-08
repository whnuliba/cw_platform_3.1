package com.chr.schedule.mapper;

import com.chr.base.BaseMapper;
import com.chr.schedule.entity.ConstantCode;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ConstantCodeMapper   extends BaseMapper<ConstantCode> {
    ConstantCode selectByBizTypeAndBizCode(String bizType,String bizCode);
    List<ConstantCode> selectByBizType(String bizType);
    List<ConstantCode> selectNodeByCategory(Integer category);
}
