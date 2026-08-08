package com.chr.sso.utils;

import com.chr.common.ApplicationContextUtils;
import com.chr.sso.SysParameterDts;
import com.chr.sso.SysService;

import java.util.List;

/**
 * SysUtils
 * 2022/12/1 9:56
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class SysUtils {
   public static SysParameterDts getSysParamValue(String sCode, String pCode){
       SysService sysService = (SysService) ApplicationContextUtils.getBean(SysService.class);
       return sysService.getSysParamValue(sCode,pCode);
    }
    public static  List<SysParameterDts> getSysParamValues(String sCode){
        SysService sysService = (SysService) ApplicationContextUtils.getBean(SysService.class);
        return sysService.getSysParamValues(sCode);
    }
}
