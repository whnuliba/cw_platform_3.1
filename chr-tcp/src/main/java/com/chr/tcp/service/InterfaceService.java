package com.chr.tcp.service;

import com.chr.common.utils.LogUtils;

import java.util.*;

/**
 * @Author: wanghao
 * @Description: InterfaceService
 * @Date: Create in 11:17 2024/6/6
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class InterfaceService {
    private static Map<Object,List> serviceObject = new HashMap<>();
    public synchronized static <T> List<T> getImplementations(Class<T> interfaceClass) {
        List<T> implementations = new ArrayList<>();
        ServiceLoader<T> serviceLoader = ServiceLoader.load(interfaceClass);
        for (T implementation : serviceLoader) {
            try {
                if(!serviceObject.containsKey(interfaceClass)){
                    serviceObject.put(interfaceClass,new ArrayList());
                }
                implementations = serviceObject.get(interfaceClass);
                implementations.add(implementation);
            } catch (Exception e) {
                LogUtils.getInstance(InterfaceService.class).error("获取通知类实例错误{}",e);
            }

        }
        return implementations;
    }
    public  static  <T> List<T> getObject(Class<T> interfaceClass){
        if(serviceObject==null || serviceObject.size()==0){
            synchronized(InterfaceService.class){
                if(serviceObject==null || serviceObject.size()==0){
                    getImplementations(interfaceClass);
                }
            }
        }
       return serviceObject.get(interfaceClass);
    }
}
