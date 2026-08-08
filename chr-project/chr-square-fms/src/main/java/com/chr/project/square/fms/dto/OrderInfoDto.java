package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author wanghao
 * @date 2021/6/29 18:20
 * VERSION 1.0
 */
@Data
public class OrderInfoDto {
   private Integer status;
   private String orderNo;
   @JsonSerialize(using= ToStringSerializer.class)
   private Long id;
   @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
   private Date createTime;
   private String lotNo;
   private String reportQty;
   @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
   private String startTime;
   @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
   private String stopTime;
   private String cellType;
   private String cellTypeName;
   private String lineNo;
   private String lineName;
   private String createUser;
   private String  workShift;
   private String workPeople;
   private String mfgOrderName; //SAP中PO单号
   private String factoryName; //工厂,THF-4210
   private String orderTypeName; //Z001-成品工单、Z002-半成品工单、Z003-返工工单、Z004-改制工单、Z005-试制工单
   private String orderStatusName;//释放
   private String  productName;
   private String productRevision;//无版本，则为1
   private BigDecimal qty;
   private String    uomName;
   @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
   private Date  plannedStartDate;
   @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
   private Date    plannedCompletionDate;
   private String   mfgLineName;//1线-A21、2线-A22
   private Boolean    isSAPSync;//默认1
   private String workCenterName;//421001-前工序、421002-中工序、421003-后工序

}
