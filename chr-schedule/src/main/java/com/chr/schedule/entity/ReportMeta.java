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
public class ReportMeta extends BaseEntity implements Serializable {

    private Integer dsType;

    private String dsUrl;

    private String dsUser;

    private String dsPwd;

    private String bizCode;

    private String bizName;

    private String bizDsc;

    private String dsDriver;

    private String scripts;

    private String bizType;

    private String bizTypeName;

    private String dsText;

    private static final long serialVersionUID = 1L;
}
