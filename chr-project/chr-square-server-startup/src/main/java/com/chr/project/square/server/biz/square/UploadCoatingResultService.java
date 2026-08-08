package com.chr.project.square.server.biz.square;

import com.chr.common.ErrorCode;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.CoatingProcess;
import com.chr.project.square.fms.service.CoatingProcessService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class UploadCoatingResultService extends AbstractDeviceParse<List<CoatingProcess>> {

    @Autowired
    private CoatingProcessService coatingProcessService;
    @Override
    protected ResponseEntity<Object> execute(List<CoatingProcess> device)
    {
        //全部保存成功200，全部失败100
        if (device == null || device.size()==0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(device.size()>200)
            return ResponseEntity.error("每次批量上传的数据不能超过200条");
        //List<CoatingProcess> data = device;
        device.forEach(c->c.setStatus(MyConstant.DeviceDataState.NEW.getValue()));
        return ResponseEntity.success(coatingProcessService.batchSave(device));
    }
}
