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
public class ConstantCode extends BaseEntity implements Serializable {
    private String bizCode;

    private String bizName;

    private String bizDsc;

    private String bizType;

    private String bizValue;

    private String udf1;

    private String udf2;

    private Integer category;

    private static final long serialVersionUID = 1L;
}
