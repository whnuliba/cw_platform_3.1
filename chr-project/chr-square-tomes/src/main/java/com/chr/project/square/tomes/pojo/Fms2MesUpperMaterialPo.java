package com.chr.project.square.tomes.pojo;

import lombok.Data;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.tomes.pojo
 * @ClassName: Fms2MesUpperMaterialPo
 * @Author: "XGP"
 * @Description: 上料接口
 * @Date: 2021/09/23 17:03
 * @Version: 1.0
 */
@Data
public class Fms2MesUpperMaterialPo {
    /**
     * 工厂编号
     */
    private String factoryName;
    /**
     * 产线编号
     */
    private String mfgLineName;
    /**
     * 设备编号
     */
    private String equipmentName;
    /**
     * 工序编号
     */
    private String specName;
    /**
     * 物料条码
     */
    private String materialName;

}
