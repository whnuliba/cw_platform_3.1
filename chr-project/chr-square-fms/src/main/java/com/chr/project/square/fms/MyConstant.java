package com.chr.project.square.fms;

/**
 * ClassName MyCaonstant
 * Description
 * Create by 王浩
 * Date 2021/7/1 10:02
 */
public interface MyConstant {
    public class ClientSystem{
        public static final String LMS="杭可物流";
        public static final String MES="宇航MES";
    }

    public class OrderNoKey{
        public static final String WORK_NO="WORK_NO";
        public static final String ORDER_NO="ORDER_NO";
        public static final String FLOW_VERSION_NO="FLOW_VERSION_NO";
        public static final String APPROVAL_NO="BS";

    }

    public enum ProcessChangeState{
        FLOW_CHANGE("流程变更",1),
        PARAM_CHANGE("参数",2);
        ProcessChangeState(String message,int value){
            this.value=value;
            this.message=message;
        }
        private int value;
        private String message;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    public enum FmsToMesTypes{
        NOT_CACHE_TO_MES("未缓存",1),
        YES_CACHE_TO_MES("已缓存",2);
        FmsToMesTypes(String message,int value){
            this.value=value;
            this.message=message;
        }
        private int value;
        private String message;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    public enum FmsToMesStates{
        WAIT("等待上传",0),
        OK("已经上传",1),
        NO("上传失败",2),
        CANCEL("取消上传",3),
        CACHE_TRG("缓存触发",4),;
        FmsToMesStates(String message,int value){
            this.value=value;
            this.message=message;
        }
        private int value;
        private String message;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    public class WorkTypes {
        //取消拦截
        public static final String CANCEL_FILTER="1001";
        //电芯报废
        public static final String INVALID="1002";
        //电芯工序拦截
        public static final String PROCESS_FILTER="1003";
    }
    public enum SplitPltStates{
         START("发起拆盘申请",0),
         END("拆盘结束",1);
         SplitPltStates(String message,int value){
           this.value=value;
           this.message=message;
         }
       private int value;
       private String message;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    public enum PltStatus{
        NG(1,"NG"),
        OK(1,"NG");
        PltStatus(int value,String name){
            this.value=value;
            this.name=name;
        }
        private int value;
        private String name;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public enum CellProcessValues{
        K1(1,"K1"),
        OCV1(2,"OCV1"),
        OCV2(3,"OCV2"),
        OCV3(4,"OCV3"),
        CAP(5,"分容容量"),
        VOLTAGE(6,"化成电压"),
        DCIR1(7,"DCIR1"),
        FIRST_LIQUID(8,"一次注液"),
        SECOND_LIQUID(9,"二次注液"),
        ENERGE(10,"分容能量"),
        COATING(11,"包膜"),
        HE_CHECK(12,"氦检"),
        LASER_WELD(13,"焊接"),
        SOC(14,"SOC"),
        ELE_SUP(15,"补电"),
        SPRIGGING(16,"插钉"),
        NAIL(17,"拔钉"),
        CHARGR_CAP(18,"化成"),
        ;
        CellProcessValues(int value,String name){
            this.value=value;
            this.name=name;
        }
        private int value;
        private String name;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
    public enum DistributionState{
        UNTREATED(0,"未处理"),
        COMPLETE(1,"已完成"),
        NORMAL(0,"正常"),
        EXP(2,"异常");
        ;
        DistributionState(int value,String message){
            this.value=value;
            this.message=message;
        }
        private int value;
        private String message;

        public int getValue() {
            return value;
        }
        public void setValue(int value) {
            this.value = value;
        }
        public String getMessage() {
            return message;
        }
        public void setMessage(String message) {
            this.message = message;
        }
    }
    public enum OrderStates{
        RUNNING(0,"运行中"),
        SUSPEND(1,"暂停"),
        CANCEL(2,"取消"),
        COMPLETE(3,"结束"),
        DOWN(4,"未激活")
        ;
        OrderStates(int value,String message){
            this.value=value;
            this.message=message;
        }
        private int value;
        private String message;

        public int getValue() {
            return value;
        }
        public void setValue(int value) {
            this.value = value;
        }
        public String getMessage() {
            return message;
        }
        public void setMessage(String message) {
            this.message = message;
        }
    }


    public enum OrderTypeName{
        Z001("Z001","成品工单"),
        Z002("Z002","半成品工单"),
        Z003("Z003","返工工单"),
        Z004("Z004","改制工单"),
        Z005("Z005","试制工单")
        ;
        OrderTypeName(String value,String message){
            this.value=value;
            this.message=message;
        }
        private String value;
        private String message;

        public String getValue() {
            return value;
        }
        public void setValue(String value) {
            this.value = value;
        }
        public String getMessage() {
            return message;
        }
        public void setMessage(String message) {
            this.message = message;
        }
    }


    public enum PltStates{
        BIND("正常组盘",0),
        SPLIT("拆盘申请",1),
        ALL_SPLIT("整框拆盘",2);
        PltStates(String message,int value){
            this.value=value;
            this.message=message;
        }
        private int value;
        private String message;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }


    public enum DataProcStates{
        UNFINISHED("未迁移",1),
        COMPLETE("已迁移",2),;
        DataProcStates(String message,int value){
            this.value=value;
            this.message=message;
        }
        private int value;
        private String message;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    enum DeviceDataState{
        NEW("最新数据",0),
        OLD("重复数据",1);
        DeviceDataState(String message,int value){
            this.value=value;
            this.message=message;
        }
        private int value;
        private String message;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }


    /**
     * 处理归档业务
     */
    enum DataMigrationState{
        ARCHIVE_CREATE("归档数据创建完成",1),
        ARCHIVE_RUNNING("归档正在进行",2),
        ARCHIVE_COMPLETE("数据归档完成",3),
        ARCHIVE_CLEAR_RUNNING("数据归档正在清除",4),
        ARCHIVE_CLEAR_COMPLETE("数据归档清除完成",5),
        ARCHIVE_PROCESS_COVER("工序覆盖,不可归档",6),
        ;
        DataMigrationState(String message,int value){
            this.value=value;
            this.message=message;
        }
        private int value;
        private String message;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }


}
