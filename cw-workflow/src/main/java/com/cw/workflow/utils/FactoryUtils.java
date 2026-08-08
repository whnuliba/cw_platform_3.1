package com.cw.workflow.utils;

import com.chr.base.FactoryBaseEntity;
import com.chr.common.CurrentFactoryHolder;

/**
 * @Author: wanghao
 * @Description: FactoryUtils
 * @Date: Create in 10:26 2023/11/15
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class FactoryUtils {
    public static void setFactory(FactoryBaseEntity entity){
        Object fcObj  = CurrentFactoryHolder.getCurrentFactory();
        if(fcObj!=null && entity!=null){
            entity.setFactoryNo(fcObj.toString());
        }
    }
}
