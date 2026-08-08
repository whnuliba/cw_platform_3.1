package com.chr.project.square.fms.pojo;

import lombok.Data;

import java.util.List;

@Data
public class BindCellPo {
   private String trayNo;
   private String deviceNo;
   private Integer state;//0组盘 ，1拆盘。2整框
    private List<Cell> cells;
    @Data
   public static class Cell{
       private String cellBarCode;
       private Integer channel;
   }
}
