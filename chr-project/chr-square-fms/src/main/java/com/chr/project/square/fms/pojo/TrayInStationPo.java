package com.chr.project.square.fms.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @Class TrayInStationPo
 * @author: wanghao
 * @Date:2022/3/15 12:36
 * @Version 1.0
 */
@Data
public class TrayInStationPo {
    private String trayNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;
    private String processCode;
    private String deviceNo;
}
