package com.chr.project.square.wcs.service;

import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.wcs.entity.Pallet;
import com.chr.project.square.wcs.entity.PalletUpdate;
import com.chr.project.square.wcs.entity.UpdateUseState;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.wcs.service
 * @ClassName: PalletService
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/08 08:37
 * @Version: 1.0
 */
public interface PalletService {
    /**
     * 获取托盘信息
     *
     * @Author XGP
     * @Date 2021/09/08 09:11
     * @param page
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> getPalletInfo(Page<Pallet> page);
    /**
     * 获取电芯信息
     *
     * @Author XGP
     * @Date 2021/09/08 09:11
     * @param page
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> getMatlInfo(Page<UpdateUseState> page);
    /**
     *  asd
     *
     * @Author XGP
     * @Date 2021/09/08 09:11
     * @param palletUpdate
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> updateLoc(PalletUpdate palletUpdate);
    /**
     * 修改电芯状态
     *
     * @Author XGP
     * @Date 2021/09/08 09:11
     * @param palletUpdate
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> updateMatlState(PalletUpdate palletUpdate);
    /**
     * 修改代码状态
     *
     * @Author XGP
     * @Date 2021/09/08 09:11
     * @param palletUpdate
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> updateCodeState(PalletUpdate palletUpdate);
    /**
     * description
     *
     * @Author XGP
     * @Date 2021/09/08 09:11
     * @param palletUpdate
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> updateInterfaceState(PalletUpdate palletUpdate);

}
