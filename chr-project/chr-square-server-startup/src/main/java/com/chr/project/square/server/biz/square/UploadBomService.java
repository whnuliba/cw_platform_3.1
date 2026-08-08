package com.chr.project.square.server.biz.square;

import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.service.BomService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.dto.BomDto;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wanghao
 * @date 2021/8/15 9:21
 * VERSION 1.0 Bom同步
 */
public class UploadBomService extends AbstractDeviceParse<BomDto> {
    @Autowired
    private BomService bomService;
    @Override
    protected ResponseEntity<Object> execute(BomDto device) {
        if(!StringUtil.isNoneEmpty(device.getBomTypeName())||!StringUtil.isNoneEmpty(device.getBomRevision()))
            return ResponseEntity.error(ErrorCode.PARAM_EMPTY);
        Result result = bomService.saveBom(device);
        if(result.isSuccess())
            return ResponseEntity.success("ok");
        return ResponseEntity.error(result.getMessage());
    }
}
