package com.chr.schedule.dto;

import lombok.Data;

import java.util.List;

/**
 * @Class CustomInfoOutputDto
 * @author: wanghao
 * @Date:2022/5/19 9:19
 * @Version 1.0
 */
@Data
public class CustomInfoOutputDto {
    private String mark;
    private String userName;
    private String myName;
    private List<CustomInfoOutputInner> items;

    @Data
    public static class CustomInfoOutputInner{
        private String item;

        private String item1;

        private String item2;
        private String item3;
    }
}
