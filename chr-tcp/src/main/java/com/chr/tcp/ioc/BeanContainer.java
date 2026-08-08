package com.chr.tcp.ioc;

import com.chr.common.ApplicationContextUtils;
import com.chr.common.StringUtil;
import com.chr.common.utils.ClassUtils;
import com.chr.common.utils.LogUtils;
import com.chr.tcp.hander.BeanHandler;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Class BeanContainer
 * @author: wanghao
 * @DSC 委托spring做bean管理器
 * @Date:2021/12/29 9:07
 * @Version 1.0
 */
public class BeanContainer {
    private static final Map<String,Object> defineBean = new ConcurrentHashMap<>();
    public static BeanHandler getBean(String bizCode){
        //先到spring里找bean，找不到在到自己实现的bean去找
        Object handler = null;
        try {
             handler = ApplicationContextUtils.getBean(bizCode);
        }catch (Exception ex){
           LogUtils.getInstance(BeanHandler.class).error("不存在bean");
        }
        if(handler!=null)
            return (BeanHandler) handler;
        if(defineBean.containsKey(bizCode))
            return (BeanHandler) defineBean.get(bizCode);
        return null;
    }
    public static void initBean(String pkg){
        List<Class<?>> classes = ClassUtils.getClasses(pkg);
        classes.forEach(c->{
            BizBean bizBeanAnnotation =  (BizBean) c.getAnnotation(BizBean.class);
            if(!c.isAnnotation() && bizBeanAnnotation!=null){
                String val = bizBeanAnnotation.value();
                if(!StringUtil.isNoneEmpty(val))
                    val = bizBeanAnnotation.name();
                if(StringUtil.isNoneEmpty(val)){
                    //加入对象到map，后期改代理对象
                    try {
                       Object o = c.newInstance();
                       if(o instanceof BeanHandler){
                           defineBean.put(val,o);
                       }

                    } catch (InstantiationException e) {
                        LogUtils.getInstance(BeanContainer.class).error("实例化对象注入IOC报错",e);
                    } catch (IllegalAccessException e) {
                        LogUtils.getInstance(BeanContainer.class).error("实例化对象注入IOC报错",e);
                    }
                }
            }
        });
    }
}
