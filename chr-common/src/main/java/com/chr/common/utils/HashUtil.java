package com.chr.common.utils;

import com.chr.common.exception.BussinessException;

import java.util.regex.Pattern;

/**
 * @Class HashUtil
 * @author: wanghao
 * @Date:2021/12/18 10:32
 * @Version 1.0
 */
public class HashUtil {
    private static final int INIT_BASE_NUMBER=65;
    private static final int DEFAULT_CAPACITY = 16;
    public static String getHashTableName(String trayNo){
        if(!vaildCode(trayNo))
            throw  new BussinessException("需要hash的编码格式不正确，hash编码只能包含字母，数字，_-");
        return String.valueOf((char)Math.addExact(Math.floorMod(Math.abs(hash(trayNo)), DEFAULT_CAPACITY),INIT_BASE_NUMBER));
    }
    /*
     *@author wanghao
     * @date 202006211218
     * @param str 输入编码参数
     * 此算法必须与c实现一致
     * hash编码计算s[0]*31^(n-1) + s[1]*31^(n-2) + ... + s[n-1] 等价于string.hashcode()
     *
     * */

    public static int hash(String str) {
        char [] value = str.toCharArray();
        int h = 0;
        if (h == 0 && value.length > 0) {
            char val[] = value;
            for (int i = 0; i < value.length; i++) {
                h = (h << 5) - h + val[i];
            }
        }
        return h;
    }
    public  static boolean vaildCode(String c) {
        String rex = "[a-zA-Z0-9_-]+";
        return Pattern.matches(rex,c);
    }

}
