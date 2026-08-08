package com.chr.project.square.task.service.impl;

import com.chr.common.exception.BussinessException;
import com.chr.multds.dynamic.DataSource;
import com.chr.project.square.task.entity.PointForResultReport;
import com.chr.project.square.task.mapper.PointForResultReportMapper;
import com.chr.project.square.task.service.PointForResultReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
@Service
public class PointForResultReportServiceImpl implements PointForResultReportService {
    @Autowired
    private PointForResultReportMapper pointForResultReportMapper;
    @Override
    @DataSource("c-mes-fms-report")
    @Transactional( rollbackFor = Exception.class)
    public int batchSave(List<PointForResultReport> pointForResultReports) {
        if(pointForResultReports==null || pointForResultReports.size()==0 )
            throw new BussinessException("参数为空");
        List<PointForResultReport> list = new ArrayList<>();
        for(PointForResultReport cc:pointForResultReports){
            list.add(cc);
            if(list.size()==4){
                pointForResultReportMapper.insertBatch(list);
                list.clear();
                continue;
            }
        }
        if(list.size()>0){
            pointForResultReportMapper.insertBatch(list);
        }
        return 1;
    }
}
