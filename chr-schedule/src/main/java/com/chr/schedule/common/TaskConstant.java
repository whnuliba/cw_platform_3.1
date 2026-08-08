package com.chr.schedule.common;

/**
 * @author wanghao
 * @date 2021/6/24 7:55
 * VERSION 1.0
 */
public interface TaskConstant {
    /* WAITING:等待   PAUSED:暂停  ACQUIRED:正常执行  BLOCKED：阻塞  ERROR：错误 */
    public enum TASK_STATE {
        TASK_WAITING("WAITING", "等待"),
        TASK_PAUSED("WAITING", "暂停"),
        TASK_ACQUIRED("ACQUIRED", "正常执行"),
        TASK_BLOCKED("BLOCKED", "阻塞"),
        TASK_ERROR("ERROR", "错误");
        private String code;
        private String message;
        TASK_STATE(String code,String message){
             this.code=code;
             this.message=message;
        }
        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

}
