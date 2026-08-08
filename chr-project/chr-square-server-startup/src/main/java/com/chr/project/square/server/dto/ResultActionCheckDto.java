package com.chr.project.square.server.dto;

import lombok.Data;

import java.util.List;

/**
 * ClassName ResultActionCheckDto
 * Description
 * Create by 王浩
 * Date 2021/7/5 19:45
 */
@Data
public class ResultActionCheckDto {
    private String trayNo;
    private List<Cell> cell;
    @Data
    public static class Cell{
        private String cellBarCode;
        private int State;
        private String message;
        private Integer channel;
    }
}
