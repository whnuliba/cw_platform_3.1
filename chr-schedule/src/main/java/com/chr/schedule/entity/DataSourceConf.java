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
public class DataSourceConf extends BaseEntity implements Serializable {
    private String dsName;

    private String dsCode;

    private String desc;

    private String configure;

    private static final long serialVersionUID = 1L;
}
