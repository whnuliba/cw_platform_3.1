package com.chr.project.square.wcs.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.wcs.dto.CarryTaskInfoDto;
import com.chr.project.square.wcs.entity.CarryTaskInfo;
import com.chr.project.square.wcs.entity.CarryTaskPostDetail;
import com.chr.project.square.wcs.entity.UpdateUseState;

import java.util.List;

public interface CarryTaskInfoService  {
    Page<CarryTaskInfo> getCarryTaskInfo(Page<CarryTaskInfoDto> page);

    List<CarryTaskPostDetail>selectByTaskGroupId(String groupId);

    /**
     * 取消任务
     *
     * @Author XGP
     * @Date 2021/09/07 14:40
     * @param updateUseState
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> getCancelCarryTask(UpdateUseState updateUseState);
    /**
     * 重新下发
     *
     * @Author XGP
     * @Date 2021/09/07 14:41
     * @param updateUseState
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> getRePostTaskDetail(UpdateUseState updateUseState);
    /**
     * 强制完成
     *
     * @Author XGP
     * @Date 2021/09/07 14:41
     * @param updateUseState
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> getFinishTaskDetail(UpdateUseState updateUseState);
}
