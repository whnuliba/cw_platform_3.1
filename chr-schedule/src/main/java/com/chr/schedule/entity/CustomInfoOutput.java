package com.chr.schedule.entity;

import java.io.Serializable;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class CustomInfoOutput implements Serializable {
    private String id;

    private String userName;

    private String mark;

    private String item;

    private String item1;

    private String item2;

    private String item3;

    private static final long serialVersionUID = 1L;
}