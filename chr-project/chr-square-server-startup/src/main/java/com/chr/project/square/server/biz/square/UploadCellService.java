package com.chr.project.square.server.biz.square;

import com.chr.common.ApplicationContextUtils;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.FirstCellUploadDto;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.server.AbstractDeviceParse;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/29 16:33
 * VERSION 1.0
 * MES上传数据一注数据（FMS从这接管数据）
 * 1.判断数据适合合格（电芯数量>0,工单类型，批次不能为空，线体只能有1个）
 * 2.根据线体查询FMS系统是否存在线体（需要存在）
 * 3.根据线体Id,当前日期，工单类型查询工单 （ 需要存在，查询条件：OrderInfo.LineId， PlannedStartDate（开始时间）和PlannedCompletionDate（结束时间） 范围内，OrderInfo.OrderTypeName）
 * 4.工单状态为运行中或者未激活才可以
 * 5.判断数量
 * 6.如果数量等于订单数量，化成段结单 工单更新pdate OrderInfo set Status = 结束  where Id = 工单Id and Status = 运行中
 * 7.如果报工数量 == 0，激活工单，工单更新pdate OrderInfo set Status = 运行中  where Id = 工单Id and Status = 未激活
 * 8.根据电池条码获取电池信息（需要电池信息为不存在）
 * 9.获取拦截信息，如果带有StopProcessNo信息，设置电池信息 StopProcessId
 * 10.根据MES上传工序编码，查询工序（需要存在）
 * 11.获取电芯类型，根据电芯类型查询工艺是否配置（需要配置）
 * 12.更新工单，报工数量
 * 13.保存电池信息 （CellUpload）
 */
public class UploadCellService  extends AbstractDeviceParse<List<FirstCellUploadDto>> {
    private final static  String START_PROCESS_CODE="G7001";//负压化成编码
    @Override
    protected ResponseEntity<Object> execute(List<FirstCellUploadDto> device) {
        CellUploadService cellUploadService = (CellUploadService) ApplicationContextUtils.getBean(CellUploadService.class);
        device.forEach(c->c.setCellCreateState(Constant.CellCreateState.AUTO.getValue()));
        Result r = cellUploadService.uploadCell(device);
        if(!r.isSuccess())
           return  ResponseEntity.error(r.getMessage());
        return  ResponseEntity.success("ok");
    }
}
