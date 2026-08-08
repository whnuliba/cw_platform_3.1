package com.chr.project.square.fms.entity;

import java.io.Serializable;
import com.chr.base.BaseLongEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class TrayOrToolInfo extends BaseLongEntity implements Serializable {

    private String trayNo;

    private String trayType;

    private Integer useState;

    private int cellNumber;

    private int length;

    private int width;

    private static final long serialVersionUID = 1L;
}