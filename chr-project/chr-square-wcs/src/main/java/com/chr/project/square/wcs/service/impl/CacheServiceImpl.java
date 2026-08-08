package com.chr.project.square.wcs.service.impl;

import com.chr.common.result.ResponseEntity;
import com.chr.communication.http.HttpUtil;
import com.chr.project.square.wcs.common.WcsUrlConstant;
import com.chr.project.square.wcs.service.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.wcs.service
 * @ClassName: CacheService
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/08 16:49
 * @Version: 1.0
 */
@Service
public class CacheServiceImpl implements CacheService {
    @Autowired
    private HttpUtil httpUtil;
    @Value("${PCS.URL.PATH.ROOT}")
    private String PCS_URL_PATH_ROOT;

    @Override
    public ResponseEntity<Object> getMatlCate() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        WCS_URL_CACHE_ROOT + WcsUrlConstant.GetMatlCate, null, "{}");
        return responseEntity;
    }
}
