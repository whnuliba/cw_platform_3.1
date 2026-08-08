package com.chr.project.square.fms.pojo;

import lombok.Data;

/**
 * @Class CellUploadPo
 * @author: wanghao
 * @Date:2022/3/15 13:41
 * @Version 1.0
 */
@Data
public class CellUploadPo {
    private String CellBarCode;
    private Integer cellState;
    private String processCode;
    private String processId;
    private Integer channel;
    private Long cellTypeId;
    private String lotNo;
    private Long trayId;
    private String lineNo;
    private Long lineId;
}
