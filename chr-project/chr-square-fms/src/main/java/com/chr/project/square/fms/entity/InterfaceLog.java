package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class InterfaceLog extends BaseLongEntity implements Serializable {

    private String ip;

    private String Code;

    private Integer Type;

    private String ticket;

    private String interfaceName;

    private String bizCode;

    private String content;

    private String leftTime;

    private String rightTime;

    private static final long serialVersionUID = 1L;
}