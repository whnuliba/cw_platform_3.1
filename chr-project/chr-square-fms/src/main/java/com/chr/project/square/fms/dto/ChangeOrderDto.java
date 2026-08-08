package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @Class ChangeOrderDto
 * @author: wanghao
 * @Date:2021/12/13 8:11
 * @Version 1.0
 */
@Data
public class ChangeOrderDto {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date plannedStartDate;
    private Integer qty;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date   plannedCompletionDate;
    private String mfgOrderName;
    private String  mfgLineName;
    private String modifyUser;
}
