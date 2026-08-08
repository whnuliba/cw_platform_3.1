package com.chr.project.square.server.biz.square;

import com.chr.common.ErrorCode;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.LaserWeld;
import com.chr.project.square.fms.service.LaserWeldService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class UploadLaserWeldResultService extends AbstractDeviceParse<List<LaserWeld>> {
    @Autowired
    private LaserWeldService laserWeldService;
    @Override
    protected ResponseEntity<Object> execute(List<LaserWeld> device)
    {
        //全部保存成功200，全部失败100
        if (device == null || device.size()==0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(device.size()>200)
            return ResponseEntity.error("每次批量上传的数据不能超过200条");
        device.forEach(c->c.setStatus(MyConstant.DeviceDataState.NEW.getValue()));
        return ResponseEntity.success(laserWeldService.batchSave(device));
    }
}
