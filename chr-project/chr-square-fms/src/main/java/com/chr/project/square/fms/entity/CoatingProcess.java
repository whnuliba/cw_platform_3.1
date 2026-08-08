package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.alibaba.fastjson.annotation.JSONField;
import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 包膜工艺
 */
@Data
public class CoatingProcess extends BaseLongEntity implements Serializable {

    private String lotNo;

    private String cellType;

    private String workNo;

    private String workShift;

    private Integer deviceState;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date inStation;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date outStation;

    private String cellBarCode;

    private String workPeople;

    private String deviceNo;

    private Integer cellState;

    private String processName;
    //厚度压力
    private String thickPressure;
    //单位
    private String unit;
    //厚度
    private BigDecimal thick;
    private BigDecimal width;
    //宽度1
    private BigDecimal width1;
    //宽度2
    private BigDecimal width2;
    //宽度3
    private BigDecimal width3;
    //宽度4
    private BigDecimal width4;
    //正极极高
    private BigDecimal height1;
    //负极极高
    private BigDecimal height2;
    //正极肩高
    private BigDecimal height3;
    //负极肩高
    private BigDecimal height4;
    //平整度
    private BigDecimal flatness;
    //漏电流 mA
    private String leakageCurrent;
    //测试电压 kv
    private String voltage;
    //测试电流 mA
    private String current;
    //测试耗时
    private Float testTime;
    //线体ID
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;
    //工序明细ID
    private String processId;
    //流程版本
    private String flowVersion;
    //流程编码
    private String flowCode;
    //备注
    private String remark;
    //底部蓝膜折边宽度
    private BigDecimal btmBlueWidth;
    //侧边蓝膜重叠宽度
    private BigDecimal sideBlueWidth;
    //顶贴片粘贴偏移量
    private BigDecimal topOffset;
    //测试开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    //尺寸位/压力 kgf
    private BigDecimal sizePress;
    //绝缘位/压力 kgf
    private BigDecimal insulationPress;
    //尺寸检测结果
    private BigDecimal sizeResult;
    //绝缘检测结果
    private BigDecimal insulationResult;
    //重量检测结果 0是NG  1是OK
    private BigDecimal weightResult;
    //电芯重量
    private BigDecimal weight;

    private String errorCode;

    /**是否复测*/
    private Integer retest;

    private static final long serialVersionUID = 1L;
}