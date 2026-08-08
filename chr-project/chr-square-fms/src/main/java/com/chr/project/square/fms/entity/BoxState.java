package com.chr.project.square.fms.entity;

import java.io.Serializable;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class BoxState implements Serializable {
    private Long id;

    private String boxCode;

    private String row;

    private String layer;

    private String col;

    private String auto;

    private String alarm;

    private String run;

    private String step;

    private String rackCode;

    private String message;

    private String press;

    private String NPress;

    private String temp;

    private String upLimit;

    private String downDown;

    private String faultChannel;

    private static final long serialVersionUID = 1L;
}