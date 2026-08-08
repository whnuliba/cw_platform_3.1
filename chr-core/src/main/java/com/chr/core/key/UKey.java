package com.chr.core.key;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @Author: wanghao
 * @Description: UKey
 * @Date: Create in 13:34 2023/7/20
 * @Modified by: wanghao
 * @ProjectName: chr-platform
 */
@Data
public class UKey {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date initDate; //初始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date expireDate; //过期时间
    private int mode; //0 按日期  1 长期
    private String projectAddr;
    private String project; //项目
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date ukDate;//uk生成时间
    private Integer conUser; //并发用户数
}
