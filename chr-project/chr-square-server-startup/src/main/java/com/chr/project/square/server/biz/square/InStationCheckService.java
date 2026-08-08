package com.chr.project.square.server.biz.square;

import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.ProcessFlowView;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.dto.InStationByCellCheckDto;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ClassName InStationCheckService
 * Description 电芯入站校验
 * Create by 王浩
 * Date 2021/7/5 12:38
 * 1.根据电池条码 查询电池信息（需要存在）
 * 2.如果电芯状态为<100 或者>=200 为NG 其他是正常
 * 3.判断该电芯是否存在托盘Id(不能存在)
 * 4.判断FMS与设备发送的工序编码是否相同（需要相同）
 */
public class InStationCheckService extends AbstractDeviceParse<InStationByCellCheckDto> {
    private static final List<String> PASS_PROCESS_AFTER_VOTING=new ArrayList<String>()
    {
        {
            this.add("G7006");
            this.add("G7007");
            this.add("G7008");
            this.add("H9003");
        }
    };
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Override
    protected ResponseEntity<Object> execute(InStationByCellCheckDto device) {
        if(!StringUtil.isNoneEmpty(device.getCellBarCode()) || !StringUtil.isNoneEmpty(device.getProcessCode()))
            return ResponseEntity.error("电芯条码或工序为空");
        //获取到电池信息
        CellUploadView cellUploadView = cellUploadService.selectByCellBarCode(device.getCellBarCode());
        if(cellUploadView==null)
            return ResponseEntity.error(ErrorCode.NOT_ONLINE);
        //若当前电芯所在工序和系统记录所在的工序一样，则允许过站，只允许二注、氦检、包膜，NG后可以复投
        if(!PASS_PROCESS_AFTER_VOTING.contains(device.getProcessCode()) && !CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellUploadView.getCellState())))
            return ResponseEntity.error("当前电芯入站异常，当前电芯不是正常状态，而是NG状态;NG电芯编码【"+cellUploadView.getErrorCode()+"】;电芯"+device.getCellBarCode());
        //通过电芯获取到流程
        if(StringUtil.isNoneEmpty(cellUploadView.getTrayId())){
            return ResponseEntity.error("当前电芯存在托盘信息，托盘号【"+cellUploadView.getTrayNo()+"】，入站校验失败，电芯"+device.getCellBarCode());
        }
        //判断电芯是否已经被拦截
        //获取流程
        Result<List<ProcessFlowView>> listResult= processFlowService.getProcessFlows(cellUploadView.getCellTypeId());
        if(!listResult.isSuccess()){
            return ResponseEntity.error(MessageFormat.format("当前电芯{0}数据状态存在异常，原因：系统不存在当前记录得到工序流程"
                    ,device.getCellBarCode()));
        }
        List<ProcessFlowView> flowViews = listResult.getData();
        Optional<ProcessFlowView> optional = flowViews.stream().filter(c->device.getProcessCode().equals(c.getProcessCode())).findFirst();
        if(!optional.isPresent()){
            return ResponseEntity.error(MessageFormat.format("当前电芯{0}数据状态存在异常，原因：系统不存在当前记录得到工序流程"
                    ,device.getCellBarCode()));
        }
        ProcessFlowView processFlowView = optional.get();
        //判断电芯是否已经被拦截，若已经被拦截需要NG掉
        if(StringUtil.isNoneEmpty(cellUploadView.getStopProcessCode())){
        {
          Optional<ProcessFlowView> optionalStop = flowViews.stream().filter(c->cellUploadView.getStopProcessCode().equals(c.getProcessCode())).findFirst();
             if(optionalStop.isPresent()){
                  ProcessFlowView processFlowViewStop = optionalStop.get();
                  if(processFlowViewStop.getFlowSort()<=processFlowView.getFlowSort())
                    return ResponseEntity.error("当前电芯入站异常，当前电芯已经被拦截，拦截工序:"+cellUploadView.getStopProcessCode());
              }
         }
        }
        //判断是否可以过站
        if(cellUploadView.getProcessCode()!=null && cellUploadView.getProcessCode().equals(device.getProcessCode()))
            return ResponseEntity.success("ok");
        else {
            return ResponseEntity.error("当前电芯入站异常，电芯当前工序应该是:"+cellUploadView.getProcessName());
        }
    }
}
