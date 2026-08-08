package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class BomSubItem  extends BaseEntity implements Serializable {
    private String alternateMaterialName;//替代料编号

    private String alternateMaterialRevision;//替代料版本

    private String itemId;

    private static final long serialVersionUID = 1L;
}