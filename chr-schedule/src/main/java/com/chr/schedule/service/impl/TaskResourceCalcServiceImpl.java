package com.chr.schedule.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.CurrentUserHolder;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.schedule.entity.TaskResourceCalc;
import com.chr.schedule.mapper.TaskResourceCalcMapper;
import com.chr.schedule.service.TaskResourceCalcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * TaskResourceCalcServiceImpl
 * 2022/11/3 16:28
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Service
public class TaskResourceCalcServiceImpl extends BaseServiceImpl<TaskResourceCalcMapper, TaskResourceCalc> implements TaskResourceCalcService {
    @Autowired
    private TaskResourceCalcMapper taskResourceCalcMapper;
    @Override
    protected TaskResourceCalcMapper mapper() {
        return taskResourceCalcMapper;
    }

    @Override
    protected TaskResourceCalc defaultModel() {
        return new TaskResourceCalc();
    }

    @Override
    public TaskResourceCalc selectByCalcNo(String calcNo) {
        return taskResourceCalcMapper.selectByCalcNo(calcNo);
    }

    @Override
    public TaskResourceCalc selectById(String id) {
        return taskResourceCalcMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<TaskResourceCalc> selectAll() {
        return taskResourceCalcMapper.selectAll();
    }

    @Override
    public List<TaskResourceCalc> selectByCreateUser(String viewType,String createUser,Integer status) {
        return taskResourceCalcMapper.selectByCreateUser(viewType,createUser,status);
    }

    @Override
    public Page<TaskResourceCalc> getPages(Page<TaskResourceCalc> page) {
        if(CurrentUserHolder.getCurrentUser()==null)
            throw new BussinessException("用户未登录");
        if(page.getRequestData()==null)
            page.setRequestData(new TaskResourceCalc());
         page.getRequestData().setCreateUser(CurrentUserHolder.getCurrentUser().toString());
        return super.getPages(page);
    }
}
