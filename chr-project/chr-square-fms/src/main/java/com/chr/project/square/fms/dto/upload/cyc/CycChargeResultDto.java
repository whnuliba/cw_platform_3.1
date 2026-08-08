package com.chr.project.square.fms.dto.upload.cyc;

import com.chr.project.square.fms.entity.ChargeResultDts;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/12 9:51
 * VERSION 1.0
 */
@Data
public class CycChargeResultDto {
    /**批次号*/
    private String lotNo;
    /**电池类型*/
    private String cellType;
    /**生产工单*/
    private String workNo;
    /**班次*/
    private String workShift;
    /**设备状态*/
    private Integer deviceState;
    /**进站*/
    private Date inStation;
    /**出站*/
    private Date outStation;
    /**操作人*/
    private String workPeople;
    /**设备编码*/
    private String deviceNo;
    /**工序名称*/
    private String processName;
    /**保护编码*/
    private String protectCode;
    /**线体*/
    private String lineNo;
    /**箱体*/
    private String boxCode;
    /**流程编码*/
    private String flowCode;
    /**托盘条码*/
    private String pltCode;
    /**真空度*/
    private BigDecimal vacuum;
    /**备注*/
    private String remark;
    /**是否复测*/
    private Integer retest;
    private List<SubChargeResultDto> cells;
    @Data
    public static class SubChargeResultDto{
        //cell
        private String cell;
        //状态
        private Integer state;
        //通道
        private Integer ch;
        //开始时间
        private Date bt;
        //结束时间
        private Date et;
        //总容量
        private BigDecimal cap;
        //总开始电压
        private BigDecimal bv;
        //总结束电压
        private BigDecimal ev;
        //温度
        private BigDecimal t;

        //工步信息
        private List<CellStep> steps;
        //NG信息
        private String mark;
        //错误编码
        private String err;
    }
    @Data
    public static class CellStep implements Serializable {
        //开始时间
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
        private Date bt;
        //结束时间
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
        private Date et;
        //开始容量
        private BigDecimal bca;
        //结束容量
        private BigDecimal eca;
        //开始电压
        private BigDecimal bv;
        //结束电压
        private BigDecimal ev;
        //开始电流
        private BigDecimal bc;
        //结束电流
        private BigDecimal ec;
        //开始能量
        private BigDecimal be;
        //结束能量
        private BigDecimal ee;
        //温度
        private BigDecimal t;
        //工步
        private Integer seq;

        private static final long serialVersionUID = 1L;
    }
}
