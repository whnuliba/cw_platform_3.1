package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.ProcessInfo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ProcessInfoMapper extends BaseMapper<ProcessInfo> {
    List<ProcessInfo> queryAllProcess();
    ProcessInfo selectByProcessCode(String processCode);
    List<ProcessInfo> selectByProcessCodes(List<String> list);
 }