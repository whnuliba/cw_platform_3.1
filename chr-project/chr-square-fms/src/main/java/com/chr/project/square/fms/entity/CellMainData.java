package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class CellMainData extends BaseLongEntity implements Serializable {

    private String cellType;

    private String cellTypeName;

    @JsonSerialize(using= ToStringSerializer.class)
    //@JsonFormat(shape =JsonFormat.Shape.STRING)
    private Long lineId;

    private String productName;

    private String productRevision;

    private String description;

    private String productTypeName;//产品类型

    private String productFamilyName;//产品系列

    private String materialTypeName;//物料组

    private String uomName;//单位

    private String pole;//极性

    private String workSection;//工段

    private BigDecimal inDate;//有效期

    private BigDecimal stdStartQty;//批量数(最小包装)

    private BigDecimal topLevel;//物料最高库存

    private BigDecimal bottomLevel;//物料最低库存

    private BigDecimal inventory;//库存地点

    private static final long serialVersionUID = 1L;
}