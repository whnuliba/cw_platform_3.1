package com.chr.schedule.mapper;

import com.chr.base.BaseMapper;
import com.chr.schedule.entity.TaskEsbScripts;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface TaskEsbScriptsMapper  extends BaseMapper<TaskEsbScripts> {
    int updateByPrimaryKeyWithBLOBs(TaskEsbScripts record);
    TaskEsbScripts selectScriptByTaskId(String taskId);
    int updateByPrimaryKeySelectiveByTaskId(TaskEsbScripts task);
    TaskEsbScripts selectByBussCode(String businessCode);
}
