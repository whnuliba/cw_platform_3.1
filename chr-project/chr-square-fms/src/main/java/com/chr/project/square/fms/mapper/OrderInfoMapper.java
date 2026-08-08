package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.ChangeOrderDto;
import com.chr.project.square.fms.dto.OrderInfoDto;
import com.chr.project.square.fms.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Mapper
@Repository
public interface OrderInfoMapper extends BaseLongMapper<OrderInfo> {
    OrderInfo selectByOrderNo(String orderNo);
    OrderInfo selectByMfgOrderName(String mfgOrderName);
    List<OrderInfoDto> getOrders(Page<OrderInfoDto> data);
    int getOrderTotal(Page<OrderInfoDto> data);
    OrderInfo selectByLineIdAndStatus(@Param("lineId") Long lineId,@Param("status") int status,@Param("orderTypeName") String orderTypeName);
    int updateReportQty(int reportQty,Long id,int status);
    int updateStatus(@Param("status") int status,@Param("id") Long id,@Param("state") int state);
    OrderInfo selectByLineIdAndCellType(@Param("lineId") Long lineId,@Param("cellTypeId")String cellTypeId,@Param("status") int status,@Param("orderTypeName") String orderTypeName);
    OrderInfo queryOrderNoByCurrTime(@Param("lineId") Long lineId,@Param("currTime") Date currTime,@Param("orderTypeName") String orderTypeName,@Param("list") List<Integer> list);
    List<OrderInfo> queryOrderNoByPlanDate(@Param("lineId") Long lineId,@Param("plannedStartDate") Date plannedStartDate,@Param("orderTypeName") String orderTypeName,@Param("list") List<Integer> list);
    List<OrderInfo> queryAlreadyCompleteByCurrTime(@Param("currTime") Date currTime,@Param("status") Integer status);
    int batchUpdateStatus(@Param("list") List<Long> list,@Param("status") Integer status,@Param("state") Integer state);
    int forceCompleteOrder(@Param("status") int status,@Param("id") Long id,@Param("list") List<Integer> list);

    /**
     * 修改工单信息，开始时间个结束时间
     * @param changeOrderDto
     * @return
     */
    int changeOrder(ChangeOrderDto changeOrderDto);
}