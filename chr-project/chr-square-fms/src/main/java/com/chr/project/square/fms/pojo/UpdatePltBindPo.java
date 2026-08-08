package com.chr.project.square.fms.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * @Class UpdatePltBindPo
 * @author: wanghao
 * @Date:2022/3/14 16:22
 * @Version 1.0
 */
@Data
public class UpdatePltBindPo {
    private String trayNo;
    private Long ctnId;
    private Integer layer;
    private Integer loadState;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date lastModifyTime;
    /**修改用户*/
    private String lastModifyUser;

}
