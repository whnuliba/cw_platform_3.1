package com.cw.workflow;

/**
 * @Author: wanghao
 * @Description: WfConstants
 * @Date: Create in 12:52 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface WfConstants {


    enum StartNodes{
        N,
        Y
    }
    enum ApproveStates{

        CREATE("CREATE","创建"),
        DOING("DOING","审批中"),
        REJECT("REJECT","驳回"),
        REMOVE("REMOVE","删除"),
        COMPLETE("COMPLETE","完成");

        private String name;
        private String value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        ApproveStates(String value,String name){
            this.value = value;
            this.name = name;
        }

    }


    enum ReSubmits{

        START("START","首节点"),
        CURRENT("CURRENT","本节点");

        private String name;
        private String value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        ReSubmits(String value,String name){
            this.value = value;
            this.name = name;
        }

    }

    enum NodeTypes{
        NORMAL("NORMAL","正常"),
        COND("COND","条件"),
        GROUP("GROUP","会签"),
        LEADER("LEADER","直属领导"),
        DEPT_LEADER("DEPT_LEADER","部门领导"),
        POINT_USER("POINT_USER","选择审批人"),
        K_POINT_JOB("K_POINT_JOB","跨部门岗位"),
        POINT_JOB("POINT_JOB","本部门岗位"),
        DYNAMIC("DYNAMIC","活动");

        private String name;
        private String value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        NodeTypes(String value,String name){
            this.value = value;
            this.name = name;
        }

    }
    enum ApproveRoles{
        USER("USER","用户"),
        DEPT("DEPT","部门"),
        UGROUP("UGROUP","用户组"),

        JOB("JOB","岗位");

        private String name;
        private String value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        ApproveRoles(String value,String name){
            this.value = value;
            this.name = name;
        }

    }
    enum ApproveOpinion{
        START("START","发起"),
        AGREE("AGREE","同意"),
        REJECT("REJECT","驳回");

        private String name;
        private String value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        ApproveOpinion(String value,String name){
            this.value = value;
            this.name = name;
        }

    }
    enum wtStates{
        WAIT("WAIT","待办"),
        FINISHED("FINISHED","完结"),
        REJECT("REJECT","驳回")
        ;

        private String name;
        private String value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        wtStates(String value,String name){
            this.value = value;
            this.name = name;
        }

    }
}
