package com.chr.base;

import com.chr.common.ApplicationContextUtils;
import com.chr.common.utils.LogUtils;
import com.chr.idgen.IdGenerator;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @author wanghao
 * @date 2021/6/18 8:16
 * VERSION 1.0
 */
public class BaseUtil {
    public static String getUUID(){
        return  UUID.randomUUID().toString().replace("-","");
    }

    /**
     * ID生产器
     * @param
     * @return
     */
    public static Long getLongId() {
       IdGenerator idGenerator = (IdGenerator) ApplicationContextUtils.getBean("myIdGenerator");
        try {
            return  idGenerator.getId();
        } catch (InterruptedException e) {
            LogUtils.getInstance(BaseUtil.class).error("没有获取到ID{}",e);
            throw  new RuntimeException("没有获取到ID");
        }
    }

    public static String getId() {
        IdGenerator idGenerator = (IdGenerator) ApplicationContextUtils.getBean("myIdGenerator");
        try {
            return  idGenerator.getId()+"";
        } catch (InterruptedException e) {
            LogUtils.getInstance(BaseUtil.class).error("没有获取到ID{}",e);
            throw  new RuntimeException("没有获取到ID");
        }
    }

}
