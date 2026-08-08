package com.chr.project.square.wcs.entity;

import lombok.Data;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.wcs.entity
 * @ClassName: PalletUpdate
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/08 09:13
 * @Version: 1.0
 */
@Data
public class PalletUpdate {
    private String id;
    private String locCode;
    private String pltDir;
    private String matlState;
    private String carryState;
    private String matlCateId;
    private String codeState;
    private String interfaceState;
}
