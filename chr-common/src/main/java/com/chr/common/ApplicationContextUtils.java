package com.chr.common;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * @author wanghao
 * @date 2021/6/13 17:39
 * VERSION 1.0
 */
@Component
public class ApplicationContextUtils  implements ApplicationContextAware {
    private static ApplicationContext context;


    @Override
    public void setApplicationContext(ApplicationContext applicationcontext)
            throws BeansException {
        ApplicationContextUtils.context = applicationcontext;
    }

    public static Object getBean(String beanName) {
        return context.getBean(beanName);
    }
    public static Object getBean(Class<?> clzz){
        return context.getBean(clzz);
    }
    //获取所有在ioc容器里面的bean的名字
    public static String[] getAllBeanNames(Class<?> clazz){
        return context.getBeanNamesForType(clazz);
    }
}
