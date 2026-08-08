package com.chr.project.square.wcs.dto;

import com.chr.project.square.wcs.entity.InvBarcodeView;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class HomeDto {
    /**数据统计*/
    private Map<String,Integer> dataCount = new HashMap<>(6);
    /**A22 - OK*/
    /**A22 - NG*/
    /**A21 - OK*/
    /**A21 - NG*/
    private Map<String, List<Integer>> barData = new HashMap<>(6);
    /**工序Array*/
    private List<String> processArray = new ArrayList<>();

    private Map<String, List<InvBarcodeView>> pieData = new HashMap<>(2);

}
