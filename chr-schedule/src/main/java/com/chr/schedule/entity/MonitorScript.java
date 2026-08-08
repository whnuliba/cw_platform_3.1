package com.chr.schedule.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author
 *
 */
@Data
public class MonitorScript extends BaseEntity implements Serializable {
    private String id;

    private Integer fileType;

    private String fileName;

    private Integer sortNum;

    private String remark;

    private Integer status;

    private Date createTime;

    private Date lastModifyTime;

    private String createUser;

    private String lastModifyUser;

    private String fileContext;

    private static final long serialVersionUID = 1L;
}
