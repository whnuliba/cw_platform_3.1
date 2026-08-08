package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseLongEntity;
import lombok.Data;

/**
 * @author
 *
 */
@Data
public class PalletContainerHis  extends BaseLongEntity implements Serializable {

    private String ctnNo;

    private String extCtnNo;

    private String ctnType;

    private String ctnArea;

    private String processId;

    private Date onTime;

    private Integer loadState;

    private String lineNo;

    private String lotNo;

    private Date unbindTime;

    private static final long serialVersionUID = 1L;
}
