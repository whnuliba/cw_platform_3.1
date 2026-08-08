package com.chr.schedule.service;

import com.chr.base.BaseService;
import com.chr.common.exception.ESBException;
import com.chr.common.result.Result;
import com.chr.schedule.entity.TaskEsbScripts;
import com.chr.schedule.esb.RegisterModel;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @Class TaskEsbService
 * @author: wanghao
 * @Date:2022/9/26 10:58
 * @Version 1.0
 */
public interface TaskEsbScriptsService  extends BaseService<TaskEsbScripts> {
    String GLOBAL_PARAMS_REQUEST_HEADER = "_esb_request_header";
    TaskEsbScripts selectScriptByTaskId(String taskId);
    int updateByPrimaryKeySelectiveByTaskId(TaskEsbScripts task);
    Result busExec(String businessCode,Object data, HttpServletRequest request, HttpServletResponse response);
    Result busExec(String businessCode,Object data);
    Result exec(RegisterModel registerModel,String businessCode) throws IOException, ESBException;
    Result exec(String businessCode);
    TaskEsbScripts selectByBussCode(String businessCode);

}
