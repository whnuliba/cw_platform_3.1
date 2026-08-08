package com.chr.project.square.task.service.impl;

import com.chr.common.exception.BussinessException;
import com.chr.multds.dynamic.DataSource;
import com.chr.project.square.task.entity.SubEleResultReport;
import com.chr.project.square.task.mapper.SubEleResultReportMapper;
import com.chr.project.square.task.service.SubEleResultReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
@Service
public class SubEleResultReportServiceImpl implements SubEleResultReportService {
    @Autowired
    private SubEleResultReportMapper subEleResultReportMapper;
    @Override
    @DataSource("c-mes-fms-report")
    @Transactional( rollbackFor = Exception.class)
    public int batchSave(List<SubEleResultReport> subEleResultReports) {
        if(subEleResultReports==null || subEleResultReports.size()==0 )
            throw new BussinessException("参数为空");
        List<SubEleResultReport> list = new ArrayList<>();
        for(SubEleResultReport cc:subEleResultReports){
            list.add(cc);
            if(list.size()==5){
                subEleResultReportMapper.insertBatch(list);
                list.clear();
                continue;
            }
        }
        if(list.size()>0){
            subEleResultReportMapper.insertBatch(list);
        }
        return 1;
    }
}
