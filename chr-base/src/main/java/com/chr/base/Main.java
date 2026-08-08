package com.chr.base;

import com.chr.common.exception.BussinessException;

/**
 * @description: some desc
 * @className Main
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2023/2/11 23:14
 */
public class Main {
    public static void main(String[] args) {
         try {
             ss();
         }catch (Exception ex){
             System.out.println(ex.getMessage());
         }
        System.out.println("over");
    }
    public static void ss(){
        throw new  BussinessException("nihao");
    }

    public static void dd(){
        throw new RuntimeException("nihao1");
    }
}
