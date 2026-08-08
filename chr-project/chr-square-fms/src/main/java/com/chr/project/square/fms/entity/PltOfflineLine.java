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
public class PltOfflineLine  extends BaseLongEntity implements Serializable {

    private String trayNo;

    private String trayType;

    private String actId;

    private String trayId;

    private String orderId;

    private String processId;

    private String nextProcessId;

    private Date onTime;

    private Integer loadState;

    private String lineNo;

    private String lotNo;

    private Long ctnId;

    private Date offlineTime;

    private static final long serialVersionUID = 1L;
}
