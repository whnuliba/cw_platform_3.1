package com.chr.project.square.fms.dto.upload;

import com.chr.project.square.fms.entity.HeCheckProcess;
import com.chr.project.square.fms.entity.TwoLiquidProcess;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class UploadHeCheckProcessDto implements Serializable {
    public List<HeCheckProcess> datas;
}
