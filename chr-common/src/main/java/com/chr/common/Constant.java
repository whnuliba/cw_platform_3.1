package com.chr.common;

/**
 * ClassName Constant
 * Description
 * Create by 王浩
 * Date 2021/4/3 15:28
 */
public interface Constant {
    public String NOT_ROLE_CODE = "ROLE_LOGIN";

    String SYS_APP_INFO = "SYSTEM";
    String UKEY_APP_CODE = "APP_CODE";
    String UKEY_APP_ADDR = "UKEY_ADDR";

    String UKEY_SECRET = "APP_SECRET";

    public String ROLE_PREFIX="ROLE_";
    public String COOKIE_TOKEN="AUTH_USER";
    public String SUPER_ADMIN_ROLE="ROLE_SUPER_ADMIN";
    public String ADMIN_ROLE="ROLE_ADMIN";
    public String SUPER_ADMIN_ACCOUNT="chradmin";
    public final static String SYS_PARAMS_PREFIX="SYS_PARAMS_";
    public final static String SYS_PARAMS_PREFIX_V2="SYS_PARAMS:";
    public final static String LOCAL_CACHE_PROCESS_PARAMS_KEY = "CELLTYPE_PROCESS_LOCAL_CACHE_KEY";
    String EXT_DATA_SOURCE_CACHE_KEY="EXT_DATA_SOURCE_CACHE_KEY_";


    /**
     * 假电芯条码
     */
    public String FAKE_CELL_BARCODE="#";
    /**
     * 任务类型
     */
    public enum JobType {
        JOB_CARRY("搬运定时器",1),
        JOB_FUNCTION("功能定时器",2);
        private int value;
        private String name;
        private JobType(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    public enum CellCreateState {
        AUTO("自动",1),
        HAND("手工",2);
        private int value;
        private String name;
        private CellCreateState(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    /**
     * 是否复测
     */
    public enum ReTestState {
        NORMAL("正常",0),
        RETEST("复测",1);
        private int value;
        private String name;
        private ReTestState(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    public enum CellStates {
        CANCEL("作废",299),
        NG("NG",200),
        OK("OK",100),
        PROC_EXP("工序异常",201),
        CHN_EXP("通道异常",202),
        K1_EXP("K1异常",203),
        K2_EXP("K2异常",204),
        K3_EXP("K3异常",205),
        CAP_EXP("容量异常",206),
        VO_EXP("电压异常",207),
        C_EXP("电流异常",208),
        IR_EXP("内阻异常",209),
        FIR_LIQUID_EXP("一次注液异常",210),
        SEC_LIQUID_EXP("二次注液异常",211),
        HE_EXP("氦检异常",212),
        LASER_EXP("焊接异常",213),
        COAT_EXP("包膜异常",214),
        CHARGE_EXP("化成异常",215),
        POINT_EXP("分容异常",216),
        SOC_EXP("SOC异常",217),
        ELE_EXP("补电异常",218),
        SIGMA_EXP("西格玛异常",219),
        FILTER_EXP("电芯拦截",220),
        OCV1_IR_EXP("OCV1内阻异常",221),
        OCV1_V_EXP("OCV1电压异常",222),
        OCV2_IR_EXP("OCV2内阻异常",223),
        OCV2_V_EXP("OCV2电压异常",224),
        OCV3_IR_EXP("OCV3内阻异常",225),
        OCV3_V_EXP("OCV3电压异常",226),
        DCIR_IR_EXP("DCIR内阻异常",227),
        DCIR_V_EXP("DCIR电压异常",228),
        SELECT_V_EXP("筛选异常",229),
        CLEAN_EXP("清洗异常",230),
        VISUAL_EXP("外观检测异常",231),


        OCV4_IR_EXP("OCV4内阻异常",232),
        OCV4_V_EXP("OCV4电压异常",233),
        OCV5_IR_EXP("OCV5内阻异常",234),
        OCV5_V_EXP("OCV5电压异常",235),
        OCV6_IR_EXP("OCV6内阻异常",236),
        OCV6_V_EXP("OCV6电压异常",237),
        OCV7_IR_EXP("OCV7内阻异常",238),
        OCV7_V_EXP("OCV7电压异常",239),
        OCV8_IR_EXP("OCV8内阻异常",240),
        OCV8_V_EXP("OCV8电压异常",241),
        OCV0_IR_EXP("OCV0内阻异常",242),
        OCV0_V_EXP("OCV0电压异常",245),


        OK_GRADE_A("A档",151),
        OK_GRADE_B("B档",152),
        OK_GRADE_C("C档",153),
        OK_GRADE_D("D档",154),
        OK_GRADE_E("E档",155),
        OK_GRADE_F("F档",156),
        OK_GRADE_G("G档",157),
        OK_GRADE_H("H档",158),
        OK_GRADE_I("I档",159),
        OK_GRADE_J("J档",160),
        OK_GRADE_K("K档",161),
        OK_GRADE_L("L档",162),
        OK_GRADE_M("M档",163),
        OK_GRADE_N("N档",164),
        OK_GRADE_O("O档",165),
        OK_GRADE_P("P档",166),
        OK_GRADE_Q("Q档",167),
        OK_GRADE_R("R档",168),
        OK_GRADE_S("S档",169),
        OK_GRADE_T("T档",170),
        RE_TEST("复测",301),
        FIR_LIQUID_RE_TEST("一次注液复测",310),
        SEC_LIQUID_RE_TEST("二次注液复测",311),
        HE_RE_TEST("氦检复测",312),
        LASER_RE_TEST("焊接复测",313),
        COAT_RE_TEST("包膜复测",314),
        CHARGE_RE_TEST("化成复测",315),
        POINT_RE_TEST("分容复测",316),
        SOC_RE_TEST("SOC复测",317),
        ELE_RE_TEST("补电复测",318),
        OCV1_IR_TEST("OCV1内阻复测",321),
        OCV1_V_TEST("OCV1电压复测",322),
        OCV2_IR_TEST("OCV2内阻复测",323),
        OCV2_V_TEST("OCV2电压复测",324),
        OCV3_IR_TEST("OCV3内阻复测",325),
        OCV3_V_TEST("OCV3电压复测",326),
        DCIR_IR_TEST("DCIR内阻复测",327),
        DCIR_V_TEST("DCIR电压复测",328),
        SELECT_V_TEST("筛选异常复测",329),

        CLEAN_TEST("清洗复测",330),
        VISUAL_TEST("外观检测复测",331),
        OCV4_IR_TEST("OCV4内阻复测",332),
        OCV4_V_TEST("OCV4电压复测",333),
        OCV5_IR_TEST("OCV5内阻复测",334),
        OCV5_V_TEST("OCV5电压复测",335),
        OCV6_IR_TEST("OCV6内阻复测",336),
        OCV6_V_TEST("OCV6电压复测",337),
        OCV7_IR_TEST("OCV7内阻复测",338),
        OCV7_V_TEST("OCV7电压复测",339),
        OCV8_IR_TEST("OCV8内阻复测",340),
        OCV8_V_TEST("OCV8电压复测",341),
        OCV0_IR_TEST("OCV0内阻复测",342),
        OCV0_V_TEST("OCV0电压复测",345),
        ;
        private int value;
        private String name;
        private CellStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    public enum ProcessSkip{
        SKIP("跳",1),
        UNSKIP("过",2);
        private int value;
        private String name;
        private ProcessSkip(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    public enum RequestProcessStates{
        NORMAL("正常",0),
        RETEST("复测",1);
        private int value;
        private String name;
        private RequestProcessStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    public enum ProcessChangeTypes{
        NEW("新建",0),//对于已经审批的工艺，则提示表示未执行任何变更
        PARAM("参数变更",1),
        FLOW("流程变更",2),
        DELETE("删除流程",3);//流程变更包含参数变跟
        private int value;
        private String name;
        private ProcessChangeTypes(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    public enum ApprovalStatus {
        SAVE("暂存",0),
        APPROVAL("审批中",1),
        COMPLETE("完结",2),
        CANCEL("取消",3),
        RETURN("退回",4),
        INVALID("作废",5),
        AGREE("同意",6),
        WAIT("待审批",7),
        CHANGE("变更",8),
        DELETE("删除",9),
        ARCHIVE("归档",10);
        private int value;
        private String name;
        private ApprovalStatus(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    public enum IOFlags {
        IN("入库",1),
        OUT("出库",2);
        private int value;
        private String name;
        private IOFlags(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    /**
     * 位置类型
     */
    public enum PosTypes {
        HC("化成柜",0),
        FR("分容柜",1),
        CHARGE("充电柜",3),
        NORMAL("常温静置",4),
        HIGH("高温静置",5);
        private int value;
        private String name;
        private PosTypes(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }


    public enum LineStates {
        ONLINE("上料",0),
        PRODUCTION("生产中",1),
        FMS_SUBMIT("化成报工",2),
        PKG_SUBMIT("包膜报工",3),
        OFFLINE("下线",4),
        ;
        private int value;
        private String name;
        private LineStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    public enum RackLoadStates {
        NULL("空置",0),
        MOVE_IN("移入分配",1),
        MOVE_IN_LOCK("移入锁定",2),
        LOAD("装载",3),
        MOVE_OUT("移出分配",4),
        MOVE_OUT_LOCK("移出锁定",5);
        private int value;
        private String name;
        private RackLoadStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    public enum RackMoveStates {
        NONE("不限定",0),
        NOT_IN("禁入",1),
        NOT_OUT("禁出",2);
        private int value;
        private String name;
        private RackMoveStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    /**
     * 有效状态
     */
    public enum UseStates{
        INVALID("无效",0),
        EFFECTIVE("有效",1);
        private int value;
        private String name;
        private UseStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    /**
     * 有效状态
     */
    public enum MenuType{
        DIR("目录菜单",0),
        FUNC("功能菜单",1),
        GROUP("菜单组",2),
        ;
        private int value;
        private String name;
        private MenuType(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    /**
     * 令牌类型
     */
    public enum TicketTypes{
        PROCESS(0,"过程参数"),
        RESULT(1,"结果参数");

        private int value;
        private String name;
        private TicketTypes(int value,String name){
            this.name=name;
            this.value=value;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    /**
     * 工装类型
     */
    public enum ToolTypes{
        PROD_TRAY("生产托盘",501),
        TEST_TRAY("试验托盘",502),
        WMS_TRAY("成品托盘",503),
        CONSTRAINT_TRAY("拘束托盘",504),
        CALIBRATION_TRAY("校准工装",505);
        private int value;
        private String name;
        private ToolTypes(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    public enum TrayFunc{

    }
    /**
     * 设备参数
     */
    public enum DeviceStates{
        ENABLE("使用",1),
        DISABLE("禁用",0);
        private int value;
        private String name;
        private DeviceStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    /**
     * 等级及其他参数定义
     */
    public enum PcsDataDefine{

        FIRE("火情",0),
        MANUAL("手工任务",100),
        AUTO("自动任务",200),
        CALIBRATION("工装校准",1000);
        private int value;
        private String name;
        private PcsDataDefine(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    /**
     * 任务下达状态
     */
    public enum TaskPostStates{
        ISSUED("已经下达",1),
        UNISSUED("未下达",0);
        private int value;
        private String name;
        private TaskPostStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    /**
     * 任务状态
     */
    public enum TaskStates{
        NORMAL("正常",1),
        CANCEL("取消",0);
        private int value;
        private String name;
        private TaskStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    /**
     * 任务执行状态
     */
    public enum TaskExeStates{
        COMPLETE("完成",1),
        UNFINISHED("未完成",0);
        private int value;
        private String name;
        private TaskExeStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    public enum TaskSplitStates{
        SPLIT("已拆解",1),
        UNSPLIT("未拆解",0);
        private int value;
        private String name;
        private TaskSplitStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    public class CarryTypes{
        public static Devices getDevice(int carryType){
            String type = carryType+"";
            if(type.startsWith("0"))
                return Devices.NONE;
            if(type.startsWith("1"))
                return Devices.CONVEYOR;
            if(type.startsWith("2"))
                return Devices.STACKER;
            if(type.startsWith("3"))
                return Devices.MANIPULATOR;
            return null;
        }
    }
    public enum Devices{
        NONE("位置设备",0),
        STACKER("堆垛机",1),
        CONVEYOR("输送线",2),
        MANIPULATOR("机械手",3);

        private int value;
        private String name;
        private Devices(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    //added by muwm 2021-8-20 --begin
    //通讯类型
    public enum ProtocolType{
        TCP("TCP",1),
        UDP("UDP",2),
        COM("COM",3);

        private int value;
        private String name;
        private ProtocolType(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    //设备状态
    public enum DeviceStateType {
        RUN("运行",1),
        STOP("停止",2),
        STANDBY("待机",3),
        MAINTAIN("维修",4);
        private int value;
        private String name;
        private DeviceStateType(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    /**
     * 当前FMS在用的设备状态
     */
    public enum EquipmentStates{
        STOP("停机",0),
        RUN("运行",1),
        WAIT("待机",2),
        MAINTAIN("维护",3),
        ALARM("报警",4),;
        private int value;
        private String name;
        private EquipmentStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }

    //added by muwm 2021-8-20 --end

    public enum LocTypes{
        WARE("库位",1),
        LINE("巷道",2),
        AREA("货区",3),
        RACK("货架",4),
        STATION("站台",5),
        STATIONS("站台组",6);
        private int value;
        private String name;
        private LocTypes(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    public enum PltCarryStates{
        STATIC("静止",0),
        WAIT_CARRY("等待搬运",1),
        CARRY("正在搬运",2),
        PALLET("正在码垛",3),
        SPLIT("正在拆垛",4),
        OPEN_DISK("正在拆盘",5),
        SPLIT_DISK("正在拆组盘",6),
        PALLET_DISK("正在组盘",7);
        private int value;
        private String name;
        private PltCarryStates(String name,int val){
            this.name=name;
            this.value=val;
        }
        public int  getValue(){
            return value;
        }
        public String  getName(){
            return name;
        }
    }
    /**
     * 托盘状态
     */
    public enum PltLoadStates{
        NULL("控盘",0),
        FULL("非满盘",1),
        UNFULL("满盘",2);
        private String name;
        private int value;
        private PltLoadStates(String name,int val){
            this.value=val;
            this.name=name;
        }
        public String getName(){
            return name;
        }
        public int  getValue(){
            return value;
        }
    }
    public enum CarryStateDefine{
        //======================来料=================================================
        IN_COMING_PALLET_NULL_FERRY("空托盘垛摆渡_来料",1000),
        IN_COMING_PALLET_NULL_IN("空托盘垛入库_来料",1001),
        IN_COMING_OCV_IR1("OCV_IR1实托盘正常高温入库_来料",1002),
        IN_COMING_SORTING_A("A品三档回流常温静置库_来料",1003),
        IN_COMING_OCV_IR2("OCV_IR2部分回常温库_来料",1004),
        //====================================================上架站台
        UP_PALLET_NULL_FERRY("空托盘垛摆渡_开始",1010),
        UP_PALLET_NULL_IN("上架空托盘垛入库搁置_上架",1011),
        UP_OCV_IR1("OCV_IR1实托盘正常高温入库搁置_上架",1012),
        UP_SORTING_A("A品三档回流常温静置库搁置_上架",1013),
        UP_OCV_IR2("OCV_IR2部分回常温库搁置_上架",1014),
        //===================================静置=================
        LET_STAND_PALLET_NULL_IN("上架空托盘垛入库搁置_静置",1021),
        LET_STAND_OCV_IR1("OCV_IR1实托盘正常高温入库搁置_静置",1022),
        LET_STAND_SORTING_A("A品三档回流常温静置库搁置_静置",1023),
        LET_STAND_OCV_IR2("OCV_IR2部分回常温库搁置_静置",1024),

        //===================================静置=================
        OVER_PALLET_NULL_FERRY("空托盘垛摆渡_完成",1030),
        OVER_PALLET_NULL_IN("上架空托盘垛搁置_完成",1031),
        OVER_OCV_IR1("OCV_IR1实托盘正常高温搁置_完成",1032),
        OVER_SORTING_A("A品三档回流常温静置库搁置_完成",1033),
        OVER_OCV_IR2("OCV_IR2部分回常温库搁置_完成",1034),

        //===================================下架=================
        DOWN_PALLET_NULL_FERRY("空托盘垛摆渡_下架",1040),
        DOWN_PALLET_NULL_IN("空托盘垛搁置_下架",1041),
        DOWN_OCV_IR1("OCV_IR1实托盘正常高温搁置_下架",1042),
        DOWN_SORTING_A("A品三档回流常温静置库搁置_下架",1043),
        DOWN_OCV_IR2("OCV_IR2部分回常温库搁置_下架",1044),

        TO_OCV_IR2("OCV_IR2部分回常温库搁置_下架",1050);


        private int value;
        private String name;
        private CarryStateDefine(String name,int value){
            this.value=value;
            this.name=name;
        }
        public String getName(){
            return name;
        }
        public int  getValue(){
            return value;
        }

    }


}
