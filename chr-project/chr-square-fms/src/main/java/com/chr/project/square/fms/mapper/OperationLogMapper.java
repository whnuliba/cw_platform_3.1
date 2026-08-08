package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.OperationLog;
import com.chr.project.square.fms.entity.OperationLogWithBLOBs;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface OperationLogMapper extends BaseMapper<OperationLogWithBLOBs> {
    int updateByPrimaryKeyWithBLOBs(OperationLogWithBLOBs record);
}