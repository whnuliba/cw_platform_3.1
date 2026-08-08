package com.chr.project.square.server.biz.square;

import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.dto.PltOutStationCheckDto;
import com.chr.project.square.fms.dto.SplitPltApplyDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.entity.TrayOrToolInfo;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.TrayOrToolInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

/**
 * ClassName SplitPltService
 * Description 拆盘申请，MES需要计算好拆盘结果后交给PCS，这个过程需要在1秒内响应，申请的结果到现场根据现场实际开发
 * Create by 王浩
 * Date 2021/7/2 19:22
 *
 * PCS根据托盘号获取电芯数据 （ocv 后使用）
 */
public class GetPltInfoService extends AbstractDeviceParse<SplitPltApplyDto> {
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private TrayOrToolInfoService trayOrToolInfoService;
    @Override
    protected ResponseEntity<Object> execute(SplitPltApplyDto device) {
        if(!StringUtil.isNoneEmpty(device.getTrayNo()))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        TrayOrToolInfo trayOrToolInfo =trayOrToolInfoService.selectByTrayNo(device.getTrayNo());
        if(trayOrToolInfo==null)
            return ResponseEntity.error("系统不存在托盘");
        Result<List<CellUploadView>> result = cellUploadService.wcsRequestSplit(device.getTrayNo());
        if(!result.isSuccess()){
           return ResponseEntity.success(new ArrayList<String>());
        }
        List<BindCellDto> cellDtos = new ArrayList<>();
        result.getData().forEach(c->{
            BindCellDto dto = new BindCellDto();
            dto.setCellState(c.getCellState());
            dto.setCellBarCode(c.getCellBarCode());
            dto.setChannel(c.getChannel());
            cellDtos.add(dto);
        });
        return ResponseEntity.success(cellDtos,ResponseEntity.DataType.JSON);
    }
}
