package com.chr.project.square.wcs.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.chr.base.BaseUtil;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.communication.http.HttpUtil;
import com.chr.project.square.fms.entity.OperationLogWithBLOBs;
import com.chr.project.square.fms.service.OperationLogService;
import com.chr.project.square.wcs.common.PageList;
import com.chr.project.square.wcs.common.WcsUrlConstant;
import com.chr.project.square.wcs.entity.CarryJob;
import com.chr.project.square.wcs.entity.CarryRoad;
import com.chr.project.square.wcs.entity.FuncJob;
import com.chr.project.square.wcs.entity.UpdateUseState;
import com.chr.project.square.wcs.service.JobDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.wcs.service
 * @ClassName: JobDataService
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/06 10:37
 * @Version: 1.0
 */
@Service
public class JobDataServiceImpl implements JobDataService {
    @Value("${PCS.URL.PATH.ROOT}")
    private String PCS_URL_PATH_ROOT;
    @Autowired
    private HttpUtil httpUtil;
    @Autowired
    private OperationLogService operationLogService;

    @Override
    public ResponseEntity<Object> getCarryJob(Page<CarryJob> page) {
        CarryJob carryJob = page.getRequestData();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_JOB_DATA_ROOT+WcsUrlConstant.GetCarryJob, null, "{}");
       JSONArray parse = (JSONArray)responseEntity.getData();
        List<Object> collect = parse.stream().filter(item -> {
            boolean flag = true;
            JSONObject json = (JSONObject) item;
            if (carryJob.getSortNum() != null && flag != false) {
                flag = (carryJob.getSortNum() == json.getIntValue("SortNum"));
            }
            if (carryJob.getJobCode().length() > 0 && flag != false) {
                flag = json.getString("JobCode").indexOf(carryJob.getJobCode()) != -1;
            }
            if (carryJob.getJobGroup().length() > 0 && flag != false) {
                flag = json.getString("JobGroup").indexOf(carryJob.getJobGroup()) != -1;
            }
            if (carryJob.getCtrlTag() != null && flag != false) {
                flag = (carryJob.getCtrlTag() == json.getIntValue("CtrlTag"));
            }
            if (carryJob.getUseState() != null && flag != false) {
                flag = (carryJob.getUseState() == json.getIntValue("UseState"));
            }
            return flag;
        }).collect(Collectors.toList());
        Page<Object> returnPage = PageList.getReturnPage(collect,page.getCurrent(),page.getPageSize());
        return ResponseEntity.success(returnPage);
    }

    @Override
    public ResponseEntity<Object> getCarryJobItem(String JobId) {
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_JOB_DATA_ROOT+WcsUrlConstant.GetCarryJobItem+"?jobId="+JobId, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> getFuncJob(Page<FuncJob> page) {
        FuncJob funcJob = page.getRequestData();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_JOB_DATA_ROOT+WcsUrlConstant.GetFuncJob, null, "{}");
        JSONArray parse = (JSONArray)responseEntity.getData();
        List<Object> collect = parse.stream().filter(item -> {
            boolean flag = true;
            JSONObject json = (JSONObject) item;
            if (funcJob.getSortNum().length() > 0 && flag != false) {
                flag = funcJob.getSortNum().equals(json.getString("SortNum"));
            }
            if (funcJob.getJobName().length() > 0 && flag != false) {
                System.out.println(json.getString("JobName").indexOf(funcJob.getJobName()));
                flag = json.getString("JobName").indexOf(funcJob.getJobName()) != -1;
            }
            return flag;
        }).collect(Collectors.toList());
        Page<Object> returnPage =  PageList.getReturnPage(collect,page.getCurrent(),page.getPageSize());
        return ResponseEntity.success(returnPage);
    }

    @Override
    public ResponseEntity<Object> updateCarryJobUseState(UpdateUseState updateUseState) {
        String urlData = "?carryJobId="+updateUseState.getId()+"&useState="+updateUseState.getUseState();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_JOB_DATA_ROOT+WcsUrlConstant.UpdateCarryJobUseState+urlData, null, "{}");
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogWithBLOBs.setBizName("修改搬运定时器使用状态");
        operationLogService.save(operationLogWithBLOBs);
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> updateCarryJobItemUseState(UpdateUseState updateUseState) {
        String urlData = "?carryJobItemId="+updateUseState.getId()+"&useState="+updateUseState.getUseState();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_JOB_DATA_ROOT+WcsUrlConstant.UpdateCarryJobItemUseState+urlData, null, "{}");
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> updateFuncJobUseState(UpdateUseState updateUseState) {
        String urlData = "?funcJobItemId="+updateUseState.getId()+"&useState="+updateUseState.getUseState();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_JOB_DATA_ROOT+WcsUrlConstant.UpdateFuncJobUseState+urlData, null, "{}");
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogWithBLOBs.setBizName("修改定时任务使用状态");
        operationLogService.save(operationLogWithBLOBs);
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> getCarryRoad(Page<CarryRoad> page) {
        CarryRoad carryRoad = page.getRequestData();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_JOB_DATA_ROOT+WcsUrlConstant.GetCarryRoad, null, "{}");
        JSONArray parse = (JSONArray)responseEntity.getData();
        List<Object> collect = parse.stream().filter(item -> {
            boolean flag = true;
            JSONObject json = (JSONObject) item;
            if (carryRoad.getRoadCode().length() > 0 && flag != false) {
                flag = json.getString("RoadCode").indexOf(carryRoad.getRoadCode()) != -1;
            }
            if (carryRoad.getRoadName().length() > 0 && flag != false) {
                flag = json.getString("RoadName").indexOf(carryRoad.getRoadName()) != -1;
            }
            if (carryRoad.getCarryType() != null && flag != false) {
                flag = (carryRoad.getCarryType() == json.getIntValue("CarryType"));
            }
            if (carryRoad.getUseState() != null && flag != false) {
                flag = (carryRoad.getUseState() == json.getIntValue("UseState"));
            }
            return flag;
        }).collect(Collectors.toList());
        Page<Object> returnPage = PageList.getReturnPage(collect,page.getCurrent(),page.getPageSize());
        return ResponseEntity.success(returnPage);
    }

    @Override
    public ResponseEntity<Object> updateRoadCacheCount(UpdateUseState updateUseState) {
        String urlData = "?roadId="+updateUseState.getId()+"&cacheCount="+updateUseState.getCacheCount();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_JOB_DATA_ROOT+WcsUrlConstant.UpdateRoadCacheCount+urlData, null, "{}");
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogWithBLOBs.setBizName("修改路径缓存点");
        operationLogService.save(operationLogWithBLOBs);
        return responseEntity;
    }

    @Override
    public ResponseEntity<Object> updateRoadUseState(UpdateUseState updateUseState) {
        String urlData = "?roadId="+updateUseState.getId()+"&useState="+updateUseState.getUseState();
        ResponseEntity<Object> responseEntity = httpUtil.
                postJson(PCS_URL_PATH_ROOT+WcsUrlConstant.
                        PCS_URL_JOB_DATA_ROOT+WcsUrlConstant.UpdateRoadUseState+urlData, null, "{}");
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogWithBLOBs.setBizName("使用状态变更");
        operationLogService.save(operationLogWithBLOBs);
        return responseEntity;
    }
}
