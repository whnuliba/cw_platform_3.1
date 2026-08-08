package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.HeCheckProcessDto;
import com.chr.project.square.fms.entity.HeCheckProcess;

import java.util.List;

public interface HeCheckProcessService extends BaseLongService<HeCheckProcess> {

     Page<HeCheckProcess> getHeCheckProcess(Page<HeCheckProcessDto> page);
     int batchSave(List<HeCheckProcess> checkProcesses);

}