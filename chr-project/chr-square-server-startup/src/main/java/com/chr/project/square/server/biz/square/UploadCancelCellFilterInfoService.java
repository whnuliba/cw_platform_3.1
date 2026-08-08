package com.chr.project.square.server.biz.square;

import com.chr.base.BaseUtil;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.CancelCellFilterInfo;
import com.chr.project.square.fms.service.CancelCellFilterInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/16 9:41
 * VERSION 1.0 取消拦截
 */
public class UploadCancelCellFilterInfoService extends AbstractDeviceParse<List<CancelCellFilterInfo>> {
    @Autowired
    private CancelCellFilterInfoService cellFilterInfoService;
    @Override
    protected ResponseEntity<Object> execute(List<CancelCellFilterInfo> device) {
        for(CancelCellFilterInfo cancelCellFilterInfo :device ){
            if(!StringUtil.isNoneEmpty(cancelCellFilterInfo.getCellBarCode())
                    ||!StringUtil.isNoneEmpty(cancelCellFilterInfo.getLineNo()))
                return ResponseEntity.error(MessageFormat.format("电芯条码{0}或者线体{1}为空",cancelCellFilterInfo.getCellBarCode(),cancelCellFilterInfo.getLineNo()));
            cancelCellFilterInfo.saveInit();
            //WorkTypes,指定的工作类型
            cancelCellFilterInfo.setId(BaseUtil.getUUID());
            cancelCellFilterInfo.setStatus(MyConstant.DistributionState.UNTREATED.getValue());
        }
        Result result = cellFilterInfoService.batchSave(device);
        if(!result.isSuccess()) return ResponseEntity.error(result.getMessage());
        return ResponseEntity.success("ok");
    }
}
