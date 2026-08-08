package com.chr.tcp.ioc;

import java.lang.annotation.*;

/**
 * @Class BizBean
 * @author: wanghao
 * @Date:2021/12/29 9:10
 * @Version 1.0
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface BizBean {
    String name() default "";
    String value() default "";
}
