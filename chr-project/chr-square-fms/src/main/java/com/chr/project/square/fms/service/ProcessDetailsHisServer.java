package com.chr.project.square.fms.service;

import com.chr.base.BaseService;
import com.chr.project.square.fms.entity.PointsForResult;
import com.chr.project.square.fms.entity.ProcessDetails;
import com.chr.project.square.fms.entity.ProcessDetailsHis;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.fms.service
 * @ClassName: ProcessDetailsHisServer
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/08/31 09:30
 * @Version: 1.0
 */
public interface ProcessDetailsHisServer extends BaseService<ProcessDetailsHis> {

    int insertBatch(List<ProcessDetailsHis> list);

    ProcessDetailsHis selectByFlowDtId(String flowDtId);
}
