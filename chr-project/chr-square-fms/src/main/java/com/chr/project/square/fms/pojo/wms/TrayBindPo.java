package com.chr.project.square.fms.pojo.wms;

import com.chr.project.square.fms.pojo.TrayPo;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Class PltBindPo
 * @author: wanghao
 * @Date:2022/3/14 9:33
 * @Version 1.0
 */
@Data
public class TrayBindPo {
    private String ctnNo;
    private String extCtnNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;
    private List<TrayPo> trays;
}
