package com.chr.project.square.server.biz.square;

import com.chr.common.ApplicationContextUtils;
import com.chr.common.ErrorCode;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.entity.TrayOrToolInfo;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.TrayOrToolInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.dto.CellBindDto;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ClassName CellBindService
 * Description 电芯绑定
 * Create by 王浩
 * Date 2021/6/30 19:37
 * 1.根据托盘号查询工装信息（需要存在工装信息）
 * 2.根据托盘ID查询是否存在组盘信息（不能存在组盘信息）
 * 3.更新电池信息（更新TrayId,ProcessId,CellState,Channel 条件：CellBarCode,TrayId IS NULL）
 */

public class CellBindService  extends AbstractDeviceParse<CellBindDto> {
//    @Autowired
//    private CellUploadService cellUploadService;
//    @Autowired
//    private TrayOrToolInfoService trayOrToolInfoService;
//    @Autowired
//    private  PltInfoService pltInfoService;
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    protected  ResponseEntity<Object> execute(CellBindDto device) {
          if(device==null ||device.getCells()==null || device.getCells().size()==0)
              return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
          CellUploadService cellUploadService = (CellUploadService) ApplicationContextUtils.getBean(CellUploadService.class);
          TrayOrToolInfoService trayOrToolInfoService = (TrayOrToolInfoService) ApplicationContextUtils.getBean(TrayOrToolInfoService.class);
          PltInfoService pltInfoService = (PltInfoService) ApplicationContextUtils.getBean(PltInfoService.class);
          TrayOrToolInfo toolInfo = trayOrToolInfoService.selectByTrayNo(device.getTrayNo());
           if(null==toolInfo)
               return ResponseEntity.error(ErrorCode.CELL_TRAY_INFO_ISNULL);
          PltInfo pltInfo = pltInfoService.selectByTrayId(toolInfo.getId());
          if(pltInfo!=null)
              return ResponseEntity.error(ErrorCode.CELL_TRAY_INFO_IS_NOTNULL);
          List<BindCellDto> bindCellDtos = device.getCells();
          bindCellDtos.forEach(c->{
              c.setTrayId(toolInfo.getId());
              c.setCellState(null);//组盘不可变更工艺状态
          });
          return ResponseEntity.success(cellUploadService.updateTrayIdAndCellState(toolInfo,bindCellDtos));
    }
}
