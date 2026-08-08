package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author wanghao
 * @date 2021/6/29 9:50
 * VERSION 1.0 工单下发
 */
@Data
public class FirstUploadOrderDto {
    private String orderNo;

    private String lotNo;

    private Date startTime;

    private Date stopTime;

    private String cellType;

    private String lineNo;//

    private String  workShift;

    private String workPeople;

    private String mfgOrderName; //SAP中PO单号

    private String factoryName; //工厂,THF-4210

    private String orderTypeName; //Z001-成品工单、Z002-半成品工单、Z003-返工工单、Z004-改制工单、Z005-试制工单

    private String orderStatusName;//释放

    private String  productName;//订单产出品编号

    private String productRevision;//无版本，则为1

    private BigDecimal qty;//订单数量

    private String    uomName;//单位
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date  plannedStartDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date    plannedCompletionDate;

    private String   mfgLineName;//线体 1线-A21、2线-A22

    private Boolean    isSAPSync;//是否SAP同步 默认1

    private String workCenterName;// 工作中心 421001-前工序、421002-中工序、421003-后工序

    private Date  createTime;

}
