package com.chr.project.square.server.biz.cyc;

import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.pojo.wms.TrayBindPo;
import com.chr.project.square.fms.service.cyc.TrayOnLineService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.MyConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Class UploadTrayBindService
 * @author: wanghao
 * @Date:2022/3/14 9:40
 * @Version 1.0
 * @Dsc 该接口用于物流或WMS上传托盘绑定业务
 */
@Service(MyConstant.BEAN_WMS_UPLOAD_TRAY_BIND)
public class UploadTrayBindService  extends AbstractDeviceParse<TrayBindPo> {
    @Autowired
    private TrayOnLineService trayOnLineService;
    @Override
    protected ResponseEntity<Object> execute(TrayBindPo device) {
        Result result = trayOnLineService.trayBind(device);
        if(!result.isSuccess())
            return ResponseEntity.error(result.getMessage());
        return ResponseEntity.success(result.getData());
    }
}
