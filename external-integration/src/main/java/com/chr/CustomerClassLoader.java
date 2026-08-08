package com.chr;

/**
 * @Author: wanghao
 * @Description: CustomerClassLoader
 * @Date: Create in 15:50 2023/11/28
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class CustomerClassLoader extends ClassLoader{
    public Class<?> defineClass(String classPath,byte [] byteCodes){
        return defineClass(classPath,byteCodes,0,byteCodes.length);

    }
}
