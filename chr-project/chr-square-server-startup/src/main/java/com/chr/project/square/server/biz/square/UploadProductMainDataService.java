package com.chr.project.square.server.biz.square;

import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.service.CellMainDataService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.dto.ProductMainDataDto;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wanghao
 * @date 2021/8/14 13:00
 * VERSION 1.0 产品同步
 */
public class UploadProductMainDataService extends AbstractDeviceParse<ProductMainDataDto> {
    @Autowired
    private CellMainDataService cellMainDataService;
    @Override
    protected ResponseEntity<Object> execute(ProductMainDataDto device) {
        if(!StringUtil.isNoneEmpty((device.getProductName())))
            return ResponseEntity.error("产品编号不能为空");
        if(!StringUtil.isNoneEmpty((device.getProductRevision())))
            return ResponseEntity.error("产品版本号不能为空");
        if(!StringUtil.isNoneEmpty((device.getDescription())))
            return ResponseEntity.error("产品名称不能为空");
        if(!StringUtil.isNoneEmpty((device.getProductTypeName())))
            return ResponseEntity.error("产品类型不能为空");
        if(!StringUtil.isNoneEmpty((device.getProductFamilyName())))
            return ResponseEntity.error("产品系列不能为空");
        if(!StringUtil.isNoneEmpty((device.getMaterialTypeName())))
            return ResponseEntity.error("物料组不能为空");
        if(!StringUtil.isNoneEmpty((device.getUomName())))
            return ResponseEntity.error("单位不能为空");
        if(!StringUtil.isNoneEmpty((device.getPole())))
            return ResponseEntity.error("极性不能为空");
        if(!StringUtil.isNoneEmpty((device.getPole())))
            return ResponseEntity.error("工段不能为空");
        device.setCellType(device.getProductName());
        device.setCellTypeName(device.getDescription());
        int i =cellMainDataService.save(device);
        if(i<=0)
            return ResponseEntity.error("更新失败，实际更行0条");
        return ResponseEntity.success(i);
    }
}
