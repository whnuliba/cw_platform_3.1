package com.chr.project.square.tomes.pojo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class Fms2MesToSubmitCellsPo {
    private String mfgOrderName;
    private  String  specName;
    private String productName;
    private  int   qty;
    @JSONField(format = "yyyy-MM-dd hh:mm:ss")
    private Date reportDate;
    private List<String> containerNames;
    private Integer status;
    private Integer isSyncSAP;

}
