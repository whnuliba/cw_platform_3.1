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
public class OrderNoGenerator extends BaseEntity implements Serializable {
    private String classification;

    private String prefix;

    private Integer increase;

    private static final long serialVersionUID = 1L;
}