package com.chr.schedule.mapper;

import com.chr.base.BaseMapper;
import com.chr.schedule.entity.TaskResourceCalc;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface TaskResourceCalcMapper extends BaseMapper<TaskResourceCalc> {
    int updateByPrimaryKeyWithBLOBs(TaskResourceCalc record);
    TaskResourceCalc  selectByCalcNo(String calcNo);

    List<TaskResourceCalc> selectByCreateUser(String viewType,String createUser,Integer status);
    List<TaskResourceCalc> selectAll();
}