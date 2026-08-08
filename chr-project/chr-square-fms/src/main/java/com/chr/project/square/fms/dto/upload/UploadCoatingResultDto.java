package com.chr.project.square.fms.dto.upload;

import com.chr.project.square.fms.entity.CoatingProcess;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class UploadCoatingResultDto implements Serializable {
    public List<CoatingProcess> datas;
}
