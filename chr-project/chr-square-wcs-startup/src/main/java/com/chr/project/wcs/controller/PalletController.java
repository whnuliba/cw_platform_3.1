package com.chr.project.wcs.controller;

import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.wcs.entity.Pallet;
import com.chr.project.square.wcs.entity.PalletUpdate;
import com.chr.project.square.wcs.entity.UpdateUseState;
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
 * @ClassName: PalletController
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/08 08:36
 * @Version: 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.WCS_URL_PALLET_ROOT)
public class PalletController {

    @Autowired
    private PalletService palletService;

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_PALLET_INFO)
    public ResponseEntity<Object> getPalletInfo(@RequestBody Page<Pallet> page){
        return palletService.getPalletInfo(page);
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_MATL_INFO)
    public ResponseEntity<Object> getMatlInfo(@RequestBody Page<UpdateUseState> page){
        return palletService.getMatlInfo(page);
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_UPDATE_LOC)
    public ResponseEntity<Object> updateLoc(@RequestBody PalletUpdate palletUpdate){
        return palletService.updateLoc(palletUpdate);
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_UPDATE_MATL_STATE)
    public ResponseEntity<Object> updateMatlState(@RequestBody PalletUpdate palletUpdate){
        return palletService.updateMatlState(palletUpdate);
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_UPDATE_CODE_STATE)
    public ResponseEntity<Object> updateCodeState(@RequestBody PalletUpdate palletUpdate){
        return palletService.updateCodeState(palletUpdate);
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_UPDATE_INTERFACE_STATE)
    public ResponseEntity<Object> updateInterfaceState(@RequestBody PalletUpdate palletUpdate){
        return palletService.updateInterfaceState(palletUpdate);
    }




}
