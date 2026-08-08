package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.project.square.fms.entity.HisCapReport;
import com.chr.project.square.fms.mapper.HisCapReportMapper;
import com.chr.project.square.fms.service.HisCapReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.fms.service.impl
 * @ClassName: HisCapReportServiceImpl
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/22 15:18
 * @Version: 1.0
 */
@Service
public class HisCapReportServiceImpl  extends BaseServiceImpl<HisCapReportMapper, HisCapReport> implements HisCapReportService {

    @Autowired
    private HisCapReportMapper hiscapreportMapper;

    @Override
    protected HisCapReportMapper mapper() {
        return hiscapreportMapper;
    }

    @Override
    protected HisCapReport defaultModel() {
        return new HisCapReport();
    }
}
