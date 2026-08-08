package com.cw.workflow.model;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.chr.base.FactoryBaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class CwWfWorkApproveItem extends NativeBaseModel implements Serializable {


    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private String approveId;

    private String approveIpinion;

    private String item5;

    private String item1;

    private String item4;

    private String item3;

    private String item2;

    private static final long serialVersionUID = 1L;
}