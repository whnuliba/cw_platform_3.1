package com.chr.project.square.server.biz.cyc;

import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.pojo.TrayCellPo;
import com.chr.project.square.fms.service.cyc.TrayOnLineService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.MyConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Class UploadTrayCellService
 * @author: wanghao
 * @Date:2022/3/14 11:02
 * @Version 1.0
 * @Dsc 上传托盘盘电芯道系统
 */
@Service(MyConstant.BEAN_UPLOAD_WMS_TRAY_CELL)
public class UploadTrayCellService  extends AbstractDeviceParse<TrayCellPo> {
    @Autowired
    private TrayOnLineService trayOnLineService;
    @Override
    protected ResponseEntity<Object> execute(TrayCellPo device) {
        Result result = trayOnLineService.cellOnLine(device);
        if(!result.isSuccess())
           return ResponseEntity.error(result.getMessage());
        return ResponseEntity.success(result.getData());
    }
}
