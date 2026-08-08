package com.chr.project.square.fms.entity;

import java.io.Serializable;

import com.chr.base.BaseLongEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class LineInfo extends BaseLongEntity implements Serializable {

    private String lineNo;

    private String lineName;

    private static final long serialVersionUID = 1L;
}