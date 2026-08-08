package com.chr.project.square.tomes.pojo;

import lombok.Data;

import java.util.List;

/**
 * ClassName Fms2MesSplitInfoPo
 * Description 拆盘信息
 * Create by 王浩
 * Date 2021/9/25 19:44
 */
@Data
public class Fms2MesSplitInfoPo {
    private  String factoryName;
    private  String    mfgLineName;
    private  String  trayName;
    private List<Cells> containerNameList;
    @Data
    public static class Cells{
       private String containerName;
       private int containerLocation;
    }
}
