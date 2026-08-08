package com.cw.workflow.model;

import com.chr.base.FactoryBaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author
 *
 */
@Data
public class CwSeqNoGenerator extends FactoryBaseEntity implements Serializable {

    private String classification;

    private String prefix;

    private Integer increase;

    private static final long serialVersionUID = 1L;
}
