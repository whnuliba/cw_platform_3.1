package com.chr.project.square.wcs.service;

import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.wcs.entity.CarryJob;
import com.chr.project.square.wcs.entity.CarryRoad;
import com.chr.project.square.wcs.entity.FuncJob;
import com.chr.project.square.wcs.entity.UpdateUseState;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.wcs.service
 * @ClassName: JobDataService
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/06 10:37
 * @Version: 1.0
 */
public interface JobDataService  {
    /**
     * 获取搬运路径详细信息
     *
     * @Author XGP
     * @Date 2021/09/09 13:29
     * @param page
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> getCarryJob(Page<CarryJob> page);
    /**
     * description
     *
     * @Author XGP
     * @Date 2021/09/06 13:39
     * @param JobId 任务ID
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> getCarryJobItem(String JobId);
    /**
     * 获取功能定时器
     *
     * @Author XGP
     * @Date 2021/09/09 11:08
     * @param page 功能定时器参数
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> getFuncJob(Page<FuncJob> page);
    /**
     * 修改使用状态
     *
     * @Author XGP
     * @Date 2021/09/06 15:14
     * @param updateUseState 修改使用状态参数
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> updateCarryJobUseState(UpdateUseState updateUseState);
    /**
     * 修改使用状态
     *
     * @Author XGP
     * @Date 2021/09/06 15:14
     * @param updateUseState 修改使用状态参数
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> updateCarryJobItemUseState(UpdateUseState updateUseState);
    /**
     * 修改使用状态
     *
     * @Author XGP
     * @Date 2021/09/06 15:14
     * @param updateUseState 修改使用状态参数
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> updateFuncJobUseState(UpdateUseState updateUseState);
    /**
     * 获取搬运路径
     *
     * @Author XGP
     * @Date 2021/09/06 15:14
     * @param page 修改使用状态参数
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> getCarryRoad(Page<CarryRoad> page);
    /**
     * 修改使用状态参数
     *
     * @Author XGP
     * @Date 2021/09/07 10:35
     * @param updateUseState 修改使用状态参数
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> updateRoadCacheCount(UpdateUseState updateUseState);
    /**
     * 修改缓存数量
     *
     * @Author XGP
     * @Date 2021/09/07 10:35
     * @param updateUseState 修改缓存数量参数
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> updateRoadUseState(UpdateUseState updateUseState);
}
