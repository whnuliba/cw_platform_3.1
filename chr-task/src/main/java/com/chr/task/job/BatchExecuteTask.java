package com.chr.task.job;

import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.schedule.BatchTaskJob;
import com.chr.schedule.service.TaskEsbScriptsService;
import org.springframework.beans.factory.annotation.Autowired;
/**
 * @Class BatchExecuteTask
 * @author: wanghao
 * @Date:2022/9/27 16:38
 * @Version 1.0
 */
public class BatchExecuteTask extends BatchTaskJob {
    @Autowired
    private TaskEsbScriptsService taskEsbScriptsService;
    @Override
    protected void execute(Object businessCode, Object scheduleType, Object scheduleCode, Object scheduleGrpCode) {
        if(businessCode==null)
        {
            LogUtils.getInstance(this.getClass()).error("业务编码不存在");
            return;
        }
        Result result =taskEsbScriptsService.exec(businessCode.toString());
        if(!result.isSuccess())
        {
            LogUtils.getInstance(this.getClass()).error(result.getMessage());
        }
        return;
    }
}
