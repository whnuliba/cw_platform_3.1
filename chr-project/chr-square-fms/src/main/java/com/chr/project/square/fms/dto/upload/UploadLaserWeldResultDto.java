package com.chr.project.square.fms.dto.upload;

import com.chr.project.square.fms.entity.LaserWeld;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class UploadLaserWeldResultDto implements Serializable {

    public List<LaserWeld> datas;
}
