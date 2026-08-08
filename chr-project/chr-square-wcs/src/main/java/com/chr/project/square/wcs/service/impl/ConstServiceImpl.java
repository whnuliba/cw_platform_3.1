package com.chr.project.square.wcs.service.impl;

import com.chr.common.result.ResponseEntity;
import com.chr.communication.http.HttpUtil;
import com.chr.project.square.wcs.common.WcsUrlConstant;
import com.chr.project.square.wcs.service.ConstService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.wcs.service
 * @ClassName: ConstService
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/06 09:44
 * @Version: 1.0
 */
@Service
public class ConstServiceImpl implements ConstService {
    @Autowired
    private HttpUtil httpUtil;
    @Value("${PCS.URL.PATH.ROOT}")
    private String PCS_URL_PATH_ROOT;

    @Override
    public ResponseEntity<Object> GetCarryType() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetCarryType, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetMatlState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetMatlState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetCodeState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetCodeState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetMesState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetMesState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetLocType() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetLocType, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetLocFunc() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetLocFunc, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetAllocateType() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetAllocateType, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetTaskPostState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetTaskPostState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetTaskType() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetTaskType, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetTaskExecState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetTaskExecState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetRobotCmdType() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetRobotCmdType, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetDeviceState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetDeviceState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetTaskState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetTaskState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetStockerCmdType() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetStockerCmdType, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetStockerTaskUseFork() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetStockerTaskUseFork, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetForkState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetForkState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetPltCarryState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetPltCarryState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetPltLoadState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetPltLoadState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetUseState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetUseState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetJobCtrlTag() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetJobCtrlTag, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetRackMoveState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetRackMoveState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetRackDeep() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetRackDeep, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetRackPos() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetRackPos, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetRackLoadState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetRackLoadState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetRackAutoState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetRackAutoState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetRackWorkState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetRackWorkState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetDirState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetDirState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetPltFunc() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetPltFunc, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetRotateFlag() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetRotateFlag, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetCarryTaskType() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetCarryTaskType, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetHandTaskType() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetHandTaskType, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetRackCarlibratState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetRackCarlibratState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> GetRackPressState() {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                        PCS_URL_CONST_ROOT + WcsUrlConstant.GetRackPressState, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> AllConstRefresh() {
        try {
            String[] constPcs = WcsUrlConstant.constPcsUrl;
            for (int i = 0; i < constPcs.length; i++) {
                ResponseEntity<Object> responseEntity = httpUtil.
                        postJson(PCS_URL_PATH_ROOT + WcsUrlConstant.
                                PCS_URL_CONST_ROOT + constPcs[i], null, "{}");
                WcsUrlConstant.pcsConstMap.put(constPcs[i], responseEntity.getData());
            }
            return ResponseEntity.success("success");
        } catch (Exception e) {
            return ResponseEntity.success("error");
        }
    }
}
