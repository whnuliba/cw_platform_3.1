package com.chr.fms.process.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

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