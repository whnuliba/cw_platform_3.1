package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class BomItem  extends BaseEntity implements Serializable {
    private String productName;//产品编号

    private String productRevision;//产品版本

    private String specName;//扣料工序

    private String specRevision;//扣料工序版本

    private String issueControl;//扣料类型

    private BigDecimal quantityRequired;//单位用量

    private String uomName;//单位

    private String bomId;

    private List<BomSubItem> subItemList;

    private static final long serialVersionUID = 1L;
}