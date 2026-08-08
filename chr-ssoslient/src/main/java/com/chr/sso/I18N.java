package com.chr.sso;

import com.chr.common.ApplicationContextUtils;
import com.chr.common.CurrentLanguageHolder;

/**
 * I18N
 * 2022/11/1 14:58
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class I18N {
    public static String get(String code,String defaultStr){
        OperationI18nService operationI18nService= (OperationI18nService) ApplicationContextUtils.getBean(OperationI18nService.class);
        Object lang = CurrentLanguageHolder.getCurrentLanguage();
        if(lang==null)
            lang = "zh";
        return operationI18nService.i18n(code,lang.toString(),defaultStr);
    }

    public static String get(boolean i18n,String code,String defaultStr){
        if(!i18n)
            return defaultStr;
        OperationI18nService operationI18nService= (OperationI18nService) ApplicationContextUtils.getBean(OperationI18nService.class);
        Object lang = CurrentLanguageHolder.getCurrentLanguage();
        if(lang==null)
            lang = "zh";
        return operationI18nService.i18n(i18n,code,lang.toString(),defaultStr);
    }
}
