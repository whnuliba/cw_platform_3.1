package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.fms.dto
 * @ClassName: UpdateCellLineOrderType
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/12/21 16:21
 * @Version: 1.0
 */
@Data
public class UpdateCellLineOrderType {
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long orderId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long cellTypeId;
    private String cellBarCode;
}
