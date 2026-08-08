package com.chr.project.square.fms.service.impl;

import com.chr.common.exception.BussinessException;
import com.chr.project.square.fms.entity.ChargeResult;
import com.chr.project.square.fms.entity.DailyEfficiencyStatisticsByDateTime;
import com.chr.project.square.fms.mapper.DailyEfficiencyStatisticsByDateTimeMapper;
import com.chr.project.square.fms.service.DailyEfficiencyStatisticsByDateTimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.fms.service.impl
 * @ClassName: DailyEfficiencyStatisticsByDateTimeServiceImpl
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/12/15 14:55
 * @Version: 1.0
 */
@Service
public class DailyEfficiencyStatisticsByDateTimeServiceImpl implements DailyEfficiencyStatisticsByDateTimeService {

    @Autowired
    private DailyEfficiencyStatisticsByDateTimeMapper dailyEfficiencyStatisticsByDateTimeMapper;

    @Override
    public List<DailyEfficiencyStatisticsByDateTime> getDailyEfficiencyStatisticsByDateTime(DailyEfficiencyStatisticsByDateTime record) {
        return dailyEfficiencyStatisticsByDateTimeMapper.getDailyEfficiencyStatisticsByDateTime(record);
    }

    @Override
    public List<DailyEfficiencyStatisticsByDateTime> getNgDts(DailyEfficiencyStatisticsByDateTime record) {

        if (record.getProcessCode().equals("G7003")) {
            record.setTableName("ChargeResult");
        }
        if (record.getProcessCode().equals("G7006")) {
            record.setTableName("TwoLiquidProcess");
        }
        if (record.getProcessCode().equals("G7007")) {
            record.setTableName("LaserWeld");
        }
        if (record.getProcessCode().equals("G7008")){
            record.setTableName("HeCheckProcess");
        }
        if (record.getProcessCode().equals("G7009")){
            record.setTableName("PointsForResult");
        }
        if (record.getProcessCode().equals("G7011")){
            record.setTableName("OCV1");
        }
        if (record.getProcessCode().equals("G7013")){
            record.setTableName("OCV2");
        }
        if (record.getProcessCode().equals("G7014")){
            record.setTableName("SupEleResult");
        }
        if (record.getProcessCode().equals("G7015")){
            record.setTableName("DCIR");
        }
        if (record.getProcessCode().equals("H9001")){
            record.setTableName("OCV3");
        }
        if (record.getProcessCode().equals("H9003")){
            record.setTableName("CoatingProcess");
        }
        if(record.getProcessCode() == null){
            throw new BussinessException("当前工序为空。");
        }
        if(record.getTableName() == null){
            throw new BussinessException("当前工序不存在NG数");
        }
        if(record.getIsRetest() == 0){
            return dailyEfficiencyStatisticsByDateTimeMapper.getNg(record);
        }
        return dailyEfficiencyStatisticsByDateTimeMapper.getRetestNg(record);
    }
}
