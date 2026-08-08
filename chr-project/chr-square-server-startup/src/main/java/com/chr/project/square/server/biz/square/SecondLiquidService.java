package com.chr.project.square.server.biz.square;

import com.chr.common.ApplicationContextUtils;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.service.HeCheckProcessService;
import com.chr.project.square.fms.service.TwoLiquidProcessService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.fms.dto.upload.UploadSecondLiquidDto;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/30 8:23
 * VERSION 1.0
 */
public class SecondLiquidService   extends AbstractDeviceParse<List<TwoLiquidProcess>> {

    @Autowired
    private TwoLiquidProcessService twoLiquidProcessService;
    private static String processCode="10002";//和数据库记录的标准工序一直，此处是一次注液
    @Override
    protected ResponseEntity<Object> execute(List<TwoLiquidProcess> device) {
        //全部保存成功200，全部失败100
        if (device == null || device.size()==0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(device.size()>200)
            return ResponseEntity.error("每次批量上传的数据不能超过200条");
        /**判断相同电芯是否重复注液，如重复注液，上次注液数据状态变更为OLD*/
        device.forEach(c->c.setStatus(MyConstant.DeviceDataState.NEW.getValue()));
        return ResponseEntity.success(twoLiquidProcessService.batchSave(device));
    }
}
