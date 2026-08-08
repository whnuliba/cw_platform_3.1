package com.chr.project.square.fms.common;

/**
 * @author wanghao
 * @date 2021/10/18 17:55
 * VERSION 1.0
 */
public class CellStateUtils {
    public final static String OK="1";
    public final static String NG="2";
    public final static String RT="3";//复测
    public static String getCellStateFirst(int cellState){
        String state = cellState+"";
        return state.substring(0,1);
    }
    public static  String getCellStateType(String first){
        switch (first){
            case "1" :
                return "良品";
            case "2" :
                return "NG";
            case "3" :
                return "复测";
            default:
                return  "其他";
        }
    }
}
