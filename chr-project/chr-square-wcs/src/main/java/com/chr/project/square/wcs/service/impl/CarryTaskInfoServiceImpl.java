package com.chr.project.square.wcs.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.communication.http.HttpUtil;
import com.chr.project.square.fms.entity.OperationLogWithBLOBs;
import com.chr.project.square.fms.service.OperationLogService;
import com.chr.project.square.wcs.common.WcsUrlConstant;
import com.chr.project.square.wcs.dto.CarryTaskInfoDto;
import com.chr.project.square.wcs.entity.CarryTaskInfo;
import com.chr.project.square.wcs.entity.CarryTaskPostDetail;
import com.chr.project.square.wcs.entity.UpdateUseState;
import com.chr.project.square.wcs.mapper.CarryTaskInfoMapper;
import com.chr.project.square.wcs.mapper.CarryTaskPostDetailMapper;
import com.chr.project.square.wcs.service.CarryTaskInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CarryTaskInfoServiceImpl implements CarryTaskInfoService {
    @Autowired
    private HttpUtil httpUtil;

    @Value("${PCS.URL.PATH.ROOT}")
    private String PCS_URL_PATH_ROOT;

    @Autowired
    private CarryTaskInfoMapper carryTaskInfoMapper;

    @Autowired
    private CarryTaskPostDetailMapper carryTaskPostDetailMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Override
    public Page<CarryTaskInfo> getCarryTaskInfo(Page<CarryTaskInfoDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new CarryTaskInfoDto());
        List<CarryTaskInfo> lst =carryTaskInfoMapper.getCarryTaskInfo(page);
        int count = carryTaskInfoMapper.getCarryTaskInfoTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    public  List<CarryTaskPostDetail> selectByTaskGroupId(String groupId) {
        return carryTaskPostDetailMapper.selectByTaskGroupId(groupId);
    }

    @Override
    public ResponseEntity<Object> getCancelCarryTask(UpdateUseState updateUseState) {
        String urlData = "?taskGroupId="+updateUseState.getId();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_CARRY_TASK_ROOT+WcsUrlConstant.CancelCarryTask+urlData, null, "{}");
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogWithBLOBs.setBizName("取消任务状态");
        operationLogService.save(operationLogWithBLOBs);
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> getRePostTaskDetail(UpdateUseState updateUseState) {
        String urlData = "?detailId="+updateUseState.getId();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_CARRY_TASK_ROOT+WcsUrlConstant.RePostTaskDetail+urlData, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> getFinishTaskDetail(UpdateUseState updateUseState) {
        String urlData = "?detailId="+updateUseState.getId();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_CARRY_TASK_ROOT+WcsUrlConstant.FinishTaskDetail+urlData, null, "{}");
        return responseEntity;
    }


}