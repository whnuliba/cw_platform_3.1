package com.chr.project.square.server.biz.square;

import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.dto.SplitPltApplyDto;
import com.chr.project.square.fms.entity.CellUpload;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.pojo.OCV1Po;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.OCV1Service;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
/**
 * 用来查询OCV1数据接口
 */
public class RequestOcv1DataService extends AbstractDeviceParse<SplitPltApplyDto> {
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private OCV1Service ocv1Service;
    @Override
    protected ResponseEntity<Object> execute(SplitPltApplyDto device) {
        if(!StringUtil.isNoneEmpty(device.getTrayNo())){
            return ResponseEntity.error("请求托盘不能为空!");
        }
        //获取电芯
        List<OCV1Po> ocv1Pos = ocv1Service.selectOcv1ForK1ByCellBarCodes(device.getTrayNo(), MyConstant.DeviceDataState.NEW.getValue());
        if(ocv1Pos==null || ocv1Pos.size()==0)
            return  ResponseEntity.error("当前托盘未找到数据");
        return ResponseEntity.success(ocv1Pos);
    }
}
