package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.entity.BoxState;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface BoxStateMapper {
    int deleteByPrimaryKey(Long id);

    int insert(BoxState record);

    int insertSelective(BoxState record);

    BoxState selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(BoxState record);

    int updateByPrimaryKey(BoxState record);
}