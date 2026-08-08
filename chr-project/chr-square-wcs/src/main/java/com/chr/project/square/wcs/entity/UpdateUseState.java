package com.chr.project.square.wcs.entity;

import lombok.Data;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.wcs.entity
 * @ClassName: UpdateUseState
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/06 15:14
 * @Version: 1.0
 */
@Data
public class UpdateUseState {
    private String id;
    private int useState;
    private int cacheCount;
}
