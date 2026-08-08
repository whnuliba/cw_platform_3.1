package com.chr.schedule.service;

import com.chr.base.BaseService;
import com.chr.schedule.entity.TaskResourceCalc;

import java.util.List;

/**
 * TaskResourceCalcService
 * 2022/11/3 16:28
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public interface TaskResourceCalcService extends BaseService<TaskResourceCalc> {
    TaskResourceCalc  selectByCalcNo(String calcNo);
    TaskResourceCalc  selectById(String id);
    List<TaskResourceCalc> selectAll();
    List<TaskResourceCalc> selectByCreateUser(String viewType,String createUser,Integer status);

}


