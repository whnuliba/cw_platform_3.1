package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class ProductionCellDetailsView implements Serializable {
    private String id;

    private Date createTime;

    private String createUser;

    private Date lastModifyTime;

    private String lastModifyUser;

    private Integer status;

    private String orderId;

    private String lotNo;

    private Date startTime;

    private Date stopTime;

    private String cellTypeId;

    private String cellBarCode;

    private String lineId;

    private String stopProcessId;

    private String processId;

    private Integer lineState;

    private Integer cellState;

    private String trayId;

    private Integer channel;

    private BigDecimal firstInjectWeight;

    private String reason;

    private String trayNo;

    private Date l2InStation;

    private Date l2OutStation;

    private Integer l2CellState;

    private Float l2LiquidRate;

    private Date PFRInStation;

    private Date PFROutStation;

    private Integer PFRCellState;

    private BigDecimal PFRTotalCapacity;

    private BigDecimal PFREndVoltage;

    private Date OCV1InStation;

    private Date OCV1OutStation;

    private Integer OCV1CellState;

    private BigDecimal OCV1;

    private BigDecimal OCV1IMP;

    private Date OCV2InStation;

    private Date OCV2OutStation;

    private Integer OCV2CellState;

    private BigDecimal OCV2;

    private BigDecimal OCV2IMP;

    private Date OCV3InStation;

    private Date OCV3OutStation;

    private Integer OCV3CellState;

    private BigDecimal OCV3;

    private BigDecimal OCV3IMP;

    private Date DCIRInStation;

    private Date DCIROutStation;

    private Integer DCIRCellState;

    private BigDecimal DCIROCV;

    private BigDecimal DCIRIMP;

    private static final long serialVersionUID = 1L;
}