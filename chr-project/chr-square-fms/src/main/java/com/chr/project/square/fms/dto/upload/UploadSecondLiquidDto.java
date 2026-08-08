package com.chr.project.square.fms.dto.upload;

import com.chr.project.square.fms.entity.TwoLiquidProcess;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/30 8:23
 * VERSION 1.0
 */
@Data
public class UploadSecondLiquidDto implements Serializable {
    public List<TwoLiquidProcess> datas;
}
