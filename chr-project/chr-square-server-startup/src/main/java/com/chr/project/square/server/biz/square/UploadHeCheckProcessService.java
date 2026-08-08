package com.chr.project.square.server.biz.square;

import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.HeCheckProcess;
import com.chr.project.square.fms.entity.LaserWeld;
import com.chr.project.square.fms.service.HeCheckProcessService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.fms.dto.upload.UploadHeCheckProcessDto;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class UploadHeCheckProcessService  extends AbstractDeviceParse<List<HeCheckProcess>> {

    @Autowired
    private HeCheckProcessService heCheckProcessService;
    private final static String CURRENT_PROCESS_CODE="10009";
    @Override
    protected ResponseEntity<Object> execute(List<HeCheckProcess> device){
        //全部保存成功200，全部失败100
        if (device == null || device.size()==0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(device.size()>200)
            return ResponseEntity.error("每次批量上传的数据不能超过200条");
        device.forEach(c->c.setStatus(MyConstant.DeviceDataState.NEW.getValue()));
        return ResponseEntity.success(heCheckProcessService.batchSave(device));
    }

}
