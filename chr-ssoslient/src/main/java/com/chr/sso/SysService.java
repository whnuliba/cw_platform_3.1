package com.chr.sso;

import java.util.List;

/**
 * @Class SysService
 * @author: wanghao
 * @Date:2022/4/11 9:43
 * @Version 1.0
 */
public interface SysService {
    /**
     *
     * @param sCode 参数编码
     * @param pCode 参数KEY
     * @return
     */
    SysParameterDts getSysParamValue(String sCode,String pCode);
    List<SysParameterDts> getSysParamValues(String sCode);
}
