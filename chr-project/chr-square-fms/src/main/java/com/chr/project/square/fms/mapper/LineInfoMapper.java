package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.LineInfo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface LineInfoMapper extends BaseLongMapper<LineInfo> {
    LineInfo selectByLineNo(String lineNo);
    List<LineInfo> queryAll();
}