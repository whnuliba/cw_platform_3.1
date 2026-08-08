package com.chr.schedule.entity;

import java.io.Serializable;
import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author
 *
 */
@Data
public class PageMeta extends BaseEntity implements Serializable {
    private String bizType;

    private String bizName;

    private String pageCode;

    private String pageName;

    private String scripts;

    private static final long serialVersionUID = 1L;
}
