package com.chr.project.square.server.biz.square;

import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.dto.FirstLiquidWeightDto;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wanghao
 * @date 2021/6/28 13:34
 * VERSION 1.0
 */
public class FirstLiquidService  extends AbstractDeviceParse<FirstLiquidWeightDto> {
    private static String processCode="10001";//和数据库记录的标准工序一直，此处是一次注液
    @Autowired
    private CellUploadService cellUploadService;
    @Override
    protected ResponseEntity<Object> execute(FirstLiquidWeightDto firstLiquidWeightDto) {
        if(firstLiquidWeightDto==null || !StringUtil.isNoneEmpty(firstLiquidWeightDto.getCellBarCode()))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        String cellBarCode = firstLiquidWeightDto.getCellBarCode();
        CellUploadView cellUpload = cellUploadService.selectByCellBarCode(cellBarCode);
        if(cellUpload==null || cellUpload.getFirstInjectWeight()==null)
            return ResponseEntity.error("当前电芯没有找到一次注液的相关信息，可能是上层系统还未下发数据，或者电芯已经被强制注销");
        return ResponseEntity.success(cellUpload.getFirstInjectWeight());
    }
}
