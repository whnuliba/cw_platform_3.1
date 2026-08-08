package com.chr.project.square.wcs.entity;

import lombok.Data;

/**
 * @ProjectName chr-platform
 * @Package com.chr.project.square.wcs.entity
 * @ClassName Pallet
 * @Author "XGP"
 * @Description
 * @Date 2021/09/09 1537
 * @Version 1.0
 */
@Data
public class Pallet {
    private String PltCode;
    private String PltCtrlCode;
    private String PltCateName;
    private Integer LocType;
    private Integer CarryState;
    private Integer PltLoadState;
    private Integer MatlState;
}
