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
public class TaskEsbScripts extends BaseEntity implements Serializable  {

    private String taskId;

    private String scriptText;

    private static final long serialVersionUID = 1L;
}
