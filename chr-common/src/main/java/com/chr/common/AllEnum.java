package com.chr.common;

/**
 * ClassName AllEnum
 * Description
 * Create by 王浩
 * Date 2021/4/3 13:32
 */
public interface AllEnum {

    public enum UserState {
        ENABLE(0,"启用"),
        DISABLE(1,"禁用");
        private int value;
        private String name;
        UserState(int value,String name){
            this.name=name;
            this.value=value;
        }
        public int getValue() {
            return value;
        }
        public String getName() {
            return name;
        }
    }
}
