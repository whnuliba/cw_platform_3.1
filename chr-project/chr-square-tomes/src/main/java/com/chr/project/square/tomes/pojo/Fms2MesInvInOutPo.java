package com.chr.project.square.tomes.pojo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/10/22 14:58
 * VERSION 1.0 出入站 modified by muwm 2021-10-31
 */
@Data
public class Fms2MesInvInOutPo {
    private String factoryName;
    private String mfgLineName;
    private String equipmentName;
    private String specName;
    private String workFlow;
    private String workOrder;
    private String trayName;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    private List<Cells> containerNameList;
    @Data
    public static class Cells{
        private String containerName;
        private String containerLocation;
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date endTime;//出库时使用

        private String success;
        private String storageLocation;//出库时使用
    }
}
