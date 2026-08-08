package com.chr.project.square.server.dto;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * ClassName ChargeMonitorDto
 * Description 参数
 * 通道
 * 状态
 * 循环
 * 步次
 * 电流(A)
 * 总电流(A)
 * 电压(V)
 * 总电压(V)
 * 线压(V)
 * 容量(AH)
 * 能量(WH)
 * 温度(℃)
 * 真空度(kpa)
 * 步次时间
 * 相对时间
 * 绝对时间
 * Create by 王浩
 * Date 2021/9/14 19:36
 */
@Data
public class ChargeMonitorDto {
    @Data
    public static class DataMonitor{
        private Short state;
        private String box;
        private String trayNo;
        private List<cell> cells;
    }
    @Data
    public static class StateMonitor{
        private Short ps;//压合状态
        private Short ru;//运行状态
        private Short au;//自动状态
        private String box;//BOX编码
        public String mg;//BOX状态描述
        private List<ChannelState> chs;
    }
    @Data
    public static class QueryStateMonitor extends StateMonitor{
        private boolean success;
    }
    @Data
    public static class ChannelState{
        public Short ch;//通道
        public Short ss;//状态
        public String mg;//通道描述
    }
    @Data
    public static class cell{
        private String ce;//电芯
        private Short ch;//通道
        private Short sp;//步次
        private String ds; //状态
        private double vo;//电压
        private double cu;//电流
        private double lv;//线压
        private BigDecimal cp;//容量
        private double ey;//能量
        private float tm;//温度
        private float vm;//真空度
        private int st;//步次时间
        private int rt;//相对时间
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date at;//绝对时间
        private short cy;//循环
        public String ss;//通道状态
     }
}
