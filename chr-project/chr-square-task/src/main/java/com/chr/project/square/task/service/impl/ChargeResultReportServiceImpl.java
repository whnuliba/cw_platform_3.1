package com.chr.project.square.task.service.impl;

import com.chr.common.exception.BussinessException;
import com.chr.multds.dynamic.DataSource;
import com.chr.project.square.task.entity.ChargeResultReport;
import com.chr.project.square.task.mapper.ChargeResultReportMapper;
import com.chr.project.square.task.service.ChargeResultReportService;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChargeResultReportServiceImpl implements ChargeResultReportService {
    @Autowired
    private SqlSessionTemplate sqlSessionTemplate;
    @Autowired
    private ChargeResultReportMapper chargeResultReportMapper;
    @DataSource("c-mes-fms-report")
    @Transactional( rollbackFor = Exception.class)
    @Override
    public int batchSave(List<ChargeResultReport> chargeResultReport) {
        if(chargeResultReport==null || chargeResultReport.size()==0 )
            throw new BussinessException("参数为空");
        /*
        SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession(ExecutorType.BATCH,false);
        ChargeResultReportMapper mapper = (ChargeResultReportMapper) sqlSession.getMapper(ChargeResultReport.class);

        try {
            for(ChargeResultReport resultReport : chargeResultReport){
                mapper.insert(resultReport);
            }
            sqlSession.commit();
            sqlSession.clearCache();
        }catch (Exception ex){
            sqlSession.rollback();
        }*/
        List<ChargeResultReport> list = new ArrayList<>();
        for(ChargeResultReport cc:chargeResultReport){
            list.add(cc);
            if(list.size()==5){
                chargeResultReportMapper.insertBatch(list);
                list.clear();
                continue;
            }
        }
        if(list.size()>0){
            chargeResultReportMapper.insertBatch(list);
        }
        return 1;
    }
}
