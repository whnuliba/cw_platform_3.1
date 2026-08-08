package com.chr.project.square.server.biz.square;

import com.chr.cache.LockKeys;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.ResponseStatus;
import com.chr.project.square.fms.dto.FirstUploadOrderDto;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.OrderInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.TimeUnit;

/**
 * @author wanghao
 * @date 2021/6/29 18:54
 * VERSION 1.0 工单下发
 * 1.校验MES下发的开始时间，结束时间
 * 2.根据线体查询FMS线体信息（需要存在）
 * 3.根据电芯型号查询FMS电芯信息（需要存在）
 * 4.根据sap工单号 查询工单（不能存在）
 * 5.根据工单时间校验，订单类型、时间查询工单（当前不能有还未结束的工单,或者工单时间重复）
 * 6.获取内部工单号
 * 7.保存工单
 */
public class UploadOrderService  extends AbstractDeviceParse<FirstUploadOrderDto> {
    @Autowired
    private RedissonClient redissonClient;
    @Override
    protected ResponseEntity<Object> execute(FirstUploadOrderDto device) {
        if(!StringUtil.isNoneEmpty(device.getProductName())
                ||!StringUtil.isNoneEmpty(device.getMfgLineName())
                ||!StringUtil.isNoneEmpty(device.getMfgOrderName()))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        OrderInfoService orderInfoService = (OrderInfoService) ApplicationContextUtils.getBean(OrderInfoService.class);
        RLock lock =redissonClient.getLock(LockKeys.LOCK_FIRST_UPLOAD_ORDER);
        try {
            if(lock.tryLock(LockKeys.LOCK_FIRST_UPLOAD_ORDER_WAIT,LockKeys.LOCK_FIRST_UPLOAD_ORDER_TIMEOUT, TimeUnit.SECONDS)) {
                try{
                    orderInfoService.uploadOrder(device);
                }catch (Exception ex){
                    return ResponseEntity.error(ex.getMessage());
                }finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            return ResponseEntity.error(e.getMessage());
        }
        return  ResponseEntity.success(ResponseStatus.SUCCESS);
    }
}
