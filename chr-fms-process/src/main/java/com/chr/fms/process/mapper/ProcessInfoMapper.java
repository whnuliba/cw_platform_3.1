package com.chr.fms.process.mapper;

import com.chr.base.BaseMapper;
import com.chr.fms.process.entity.ProcessInfo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ProcessInfoMapper extends BaseMapper<ProcessInfo> {
    List<ProcessInfo> queryAllProcess();
    ProcessInfo selectByProcessCode(String processCode);
    List<ProcessInfo> selectByProcessCodes(List<String> list);
    ProcessInfo selectByProcessId(String id);
    List<ProcessInfo> getAllByOcv(ProcessInfo processInfo);


}