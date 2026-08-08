package com.chr.project.square.wcs.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.communication.http.HttpUtil;
import com.chr.project.square.wcs.common.PageList;
import com.chr.project.square.wcs.common.WcsUrlConstant;
import com.chr.project.square.wcs.entity.Pallet;
import com.chr.project.square.wcs.entity.PalletUpdate;
import com.chr.project.square.wcs.entity.UpdateUseState;
import com.chr.project.square.wcs.service.PalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.wcs.service.impl
 * @ClassName: PalletServiceImpl
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/08 08:37
 * @Version: 1.0
 */
@Service
public class PalletServiceImpl implements PalletService {

    @Value("${PCS.URL.PATH.ROOT}")
    private String PCS_URL_PATH_ROOT;
    @Autowired
    private HttpUtil httpUtil;

    @Override
    public ResponseEntity<Object> getPalletInfo(Page<Pallet> page) {
        Pallet data = page.getRequestData();
        data.setPltCateName(data.getPltCateName().length() < 1 ? null : data.getPltCateName());
        data.setPltCode(data.getPltCode().length() < 1 ? null : data.getPltCode());
        data.setPltCtrlCode(data.getPltCtrlCode().length() < 1 ? null : data.getPltCtrlCode());
        page.setRequestData(data);
        page.setCurrent(page.getCurrent() + 2);
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+ WcsUrlConstant.
                        WCS_URL_PALLET_ROOT+WcsUrlConstant.GetPalletInfo, null, page);
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> getMatlInfo(Page<UpdateUseState> page) {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+ WcsUrlConstant.
                        WCS_URL_PALLET_ROOT+WcsUrlConstant.GetMatlInfo, null, page);
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> updateLoc(PalletUpdate palletUpdate) {
        String urlData = "?pltId="+palletUpdate.getId()+"&locCode="+palletUpdate.getLocCode()+"&" +
                "pltDir="+palletUpdate.getPltDir();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        WCS_URL_PALLET_ROOT + WcsUrlConstant.UpdateLoc + urlData, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> updateMatlState(PalletUpdate palletUpdate) {
        String urlData = "?pltId="+palletUpdate.getId()+"&matlState="+palletUpdate.getMatlState()+"&" +
                "carryState="+palletUpdate.getCarryState()+"&matlCateId="+palletUpdate.getMatlCateId();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        WCS_URL_PALLET_ROOT + WcsUrlConstant.UpdateMatlState + urlData, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> updateCodeState(PalletUpdate palletUpdate) {
        String urlData = "?pltId="+palletUpdate.getId()+"&codeState="+palletUpdate.getCodeState();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        WCS_URL_PALLET_ROOT + WcsUrlConstant.UpdateCodeState + urlData, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> updateInterfaceState(PalletUpdate palletUpdate) {
        String urlData = "?pltId="+palletUpdate.getId()+"&interfaceState="+palletUpdate.getInterfaceState();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        WCS_URL_PALLET_ROOT + WcsUrlConstant.UpdateInterfaceState + urlData, null, "{}");
        return responseEntity;
    }
}
