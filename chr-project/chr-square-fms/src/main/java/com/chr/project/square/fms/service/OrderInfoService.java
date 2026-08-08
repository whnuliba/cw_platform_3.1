package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.ChangeOrderDto;
import com.chr.project.square.fms.dto.FirstUploadOrderDto;
import com.chr.project.square.fms.dto.OrderInfoDto;
import com.chr.project.square.fms.entity.OrderInfo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author mwm
 * @date 2021/6/23 13:19
 * VERSION 1.0
 */
public interface OrderInfoService extends BaseLongService<OrderInfo>
{
    int uploadOrder(FirstUploadOrderDto firstUploadOrderDto);
     Page<OrderInfoDto> getOrders(Page<OrderInfoDto> page);
    OrderInfo selectByOrderNo(String orderNo);
    OrderInfo selectByMfgOrderName(String mfgOrderName);
    List<OrderInfo> queryAlreadyCompleteByCurrTime(Date currTime,Integer status);
    Result updateStatus(Long id,Integer status,Integer state);
    Result batchUpdateStatus(List<Long> list, Integer status, Integer state);
    Result forceCompleteOrder(Long id);
    /**
     * 修改工单信息，开始时间个结束时间
     * @param changeOrderDto
     * @return
     */
    int changeOrder(ChangeOrderDto changeOrderDto);
}
