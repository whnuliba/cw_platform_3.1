package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class SplitPltApplyHis implements Serializable {
    private String id;

    private Date createTime;

    private String createUser;

    private Date lastModifyTime;

    private String lastModifyUser;

    private Integer status;

    private String trayNo;

    private String trayId;

    private String actId;

    private String deviceNo;

    private static final long serialVersionUID = 1L;
}