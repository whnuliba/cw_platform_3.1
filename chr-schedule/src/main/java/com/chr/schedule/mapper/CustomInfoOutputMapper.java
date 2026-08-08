package com.chr.schedule.mapper;

import com.chr.schedule.entity.CustomInfoOutput;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CustomInfoOutputMapper {
    int deleteByPrimaryKey(String id);

    int deleteByUserName(String userName,String mark);

    List<CustomInfoOutput> selectByUserName(String userName,String mark);

    int queryCountByUserName(String userName,String mark);

    int insert(CustomInfoOutput record);

    int batchInsert(List<CustomInfoOutput> list);

    int insertSelective(CustomInfoOutput record);

    CustomInfoOutput selectByPrimaryKey(String id);

    int updateByPrimaryKeySelective(CustomInfoOutput record);

    int updateByPrimaryKey(CustomInfoOutput record);
}
