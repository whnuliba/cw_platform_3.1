package com.chr.common;

/***
 * 处理当前用户的类
 */
public class CurrentLanguageHolder {
    private  static final ThreadLocal<Object> currentLanguage = new ThreadLocal<>();

    public static void  setCurrentLanguage(Object o){
        currentLanguage.set(o);
    }

    public static Object getCurrentLanguage(){
        return currentLanguage.get();
    }
    /**
     * 特殊情况需要手动清除用于，以免对系统造成oom风险
     */
    public static void removeCurrentLanguage(){
        currentLanguage.remove();
    }
}
