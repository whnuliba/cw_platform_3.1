package com.chr.schedule.esb.actuator;

import com.chr.schedule.esb.EsbTask;

import java.util.Map;

/**
 * @description: some desc
 * @className EsbActuator
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/3 8:46
 */
public interface EsbActuator {

    String GLOBAL_PARAMS_INPUT_LIST = "_esb_param_list";
    String GLOBAL_PARAMS_INPUT_STR = "_esb_param_str";String GLOBAL_PARAMS_RESULT_STR = "_esb_request_str";
    String GLOBAL_PARAMS_REQUEST_RESULT = "_esb_request_result";

    String GLOBAL_PARAMS_OUTPUT_STR = "_esb_result_str";
    String GLOBAL_SESSION_TICKET = "_esb_session_key";

    String GLOBAL_TASK_PREFIX = "_esb_";
    Object processor(EsbTask task, Map<String, Object> conf, Map<String, Object> data) throws Exception;
}
