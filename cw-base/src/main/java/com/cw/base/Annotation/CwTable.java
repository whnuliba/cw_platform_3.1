package com.cw.base.Annotation;

import com.cw.base.eo.SqlType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @Author: wanghao
 * @Description: CwTable
 * @Date: Create in 9:49 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.TYPE})
public @interface CwTable {
     String name() default "";
     String value() default "";
     String comment() default "";
     /**
      * 是否需要鉴权
      * @return
      */
     boolean authority() default false;
     SqlType sqlType() default SqlType.MYSQL;
}
