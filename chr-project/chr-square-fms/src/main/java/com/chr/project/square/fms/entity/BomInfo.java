package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class BomInfo  extends BaseEntity implements Serializable {

    private String bomName;

    private String bomRevision;

    private String bomTypeName;

    private List<BomItem> itemList;

    private static final long serialVersionUID = 1L;
}