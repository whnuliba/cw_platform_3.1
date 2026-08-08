package com.chr.project.square.task.job;

import com.chr.base.BaseUtil;
import com.chr.project.square.fms.entity.HisCapReport;
import com.chr.project.square.fms.mapper.HisCapReportMapper;
import com.chr.project.square.task.entity.HisCapReportView;
import com.chr.project.square.task.mapper.HisCapReportViewMapper;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.task.job
 * @ClassName: DailyProductionReport
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/22 10:25
 * @Version: 1.0
 */

@Service
public class DailyProductionReport extends TaskJob {

    @Autowired
    private HisCapReportViewMapper hisCapReportViewMapper;
    @Autowired
    private HisCapReportMapper hisCapReportMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    protected void execute(Object scheduleType, Object scheduleCode) {
        List<HisCapReport> saveList = new ArrayList<>();
        List<HisCapReportView> all = hisCapReportViewMapper.getAll();
        if(all.size() == 0 || hisCapReportMapper.selectCountByStatTime(all.get(0).getStatTime()) > 0){
            System.out.println("当前搜索无添加数据或当前数据已更新！");
            return;
        }
        for (HisCapReportView item : all) {
            HisCapReport hisCapReport = new HisCapReport(BaseUtil.getUUID(),item.getProcessCode(),item.getLineId()+"",item.getStatTime()
            ,item.getCellState(),item.getCellType(),item.getCellSum());
            hisCapReport.saveInit();
            saveList.add(hisCapReport);
        }

        if(saveList.size() > 0){
            int insert = hisCapReportMapper.insertList(saveList);
            System.out.println(insert);
        }
        System.out.println(all);
    }
}
