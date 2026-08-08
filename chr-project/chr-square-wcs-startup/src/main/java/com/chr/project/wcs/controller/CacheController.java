package com.chr.project.wcs.controller;

import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.wcs.entity.UpdateUseState;
import com.chr.project.square.wcs.service.CacheService;
import com.chr.project.square.wcs.service.PalletService;
import com.chr.project.wcs.common.FmsUrlConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.wcs.controller
 * @ClassName: CacheController
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/08 16:47
 * @Version: 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.WCS_URL_CACHE_ROOT)
public class CacheController {

    @Autowired
    private CacheService cacheService;

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_MATL_CATE)
    public ResponseEntity<Object> getMatlCate(){
        return cacheService.getMatlCate();
    }

}
