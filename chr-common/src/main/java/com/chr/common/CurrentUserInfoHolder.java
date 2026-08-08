package com.chr.common;

/***
 * 处理当前用户的类
 */
public class CurrentUserInfoHolder {
    private  static final ThreadLocal<Object> currentUserInfo = new ThreadLocal<>();

    public static void  setUserInfo(Object o){
        currentUserInfo.set(o);
    }

    public static Object getCurrentUserInfo(){
        return currentUserInfo.get();
    }
    /**
     * 特殊情况需要手动清除用于，以免对系统造成oom风险
     */
    public static void removeCurrentUserInfo(){
        currentUserInfo.remove();
    }
}
