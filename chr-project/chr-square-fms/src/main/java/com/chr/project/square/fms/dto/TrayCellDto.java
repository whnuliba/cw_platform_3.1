package com.chr.project.square.fms.dto;

import com.chr.project.square.fms.entity.PltInfoView;
import com.chr.project.square.fms.entity.TrayOrToolInfo;
import lombok.Data;

import java.io.Serializable;

/**
 * @author wanghao
 * @date 2021/8/23 9:17
 * VERSION 1.0
 */
@Data
public class TrayCellDto extends PltInfoView implements Serializable {
    public String cellBarCode;
    public String cellState;
    public String orderNo;
    private String lineNo;
    private String cellType;
    private String processCode;
    private String processName;
    private Integer channel;
}
