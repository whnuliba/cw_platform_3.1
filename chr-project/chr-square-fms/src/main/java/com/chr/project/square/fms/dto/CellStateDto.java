package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @author wanghao
 * @date 2021/10/18 16:09
 * VERSION 1.0
 */

public class CellStateDto {

    @Data
    public static class CellStateRowResult{
        private String processName;
        private String processCode;
        private String ng;
        private int ngCount;
        private String ok;
        private int okCount;
        private String rt;//复测
        private int rtCount;
        private Long lineId;
        private String lineNo;
    }
}
