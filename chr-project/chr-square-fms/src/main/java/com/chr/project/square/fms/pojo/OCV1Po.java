package com.chr.project.square.fms.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class OCV1Po {
    private Date inStation;
    private Date outStation;
    private String cellBarCode;
    private Integer cellState;
    @JsonProperty("OCV")
    private BigDecimal OCV;
    @JsonProperty("IMP")
    private BigDecimal IMP;
    private Integer channelNo;
}
