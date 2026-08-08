package com.chr.common;

/**
 * @Author: wanghao
 * @Description: CurrentFactoryHolder
 * @Date: Create in 18:06 2023/11/14
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class CurrentFactoryHolder {
    private  static final ThreadLocal<Object> currentFactory = new ThreadLocal<>();

    /***
     * 该方法需要在用户登录成功后调用 或者每次用户进行校验时写入该值  每次从cookie拿到用户后立即调用该函数
     * @param o 传入的当前用户参数
     */
    public static void  setFactory(Object o){
        currentFactory.set(o);
    }

    public static Object getCurrentFactory(){
        return currentFactory.get();
    }


    /**
     * 特殊情况需要手动清除用于，以免对系统造成oom风险
     */
    public static void removeCurrentFactory(){
        currentFactory.remove();
    }
}
