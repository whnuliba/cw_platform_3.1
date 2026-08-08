package com.chr.project.square.task.service;
import com.chr.project.square.task.entity.PointForResultReport;

import java.util.List;

public interface PointForResultReportService {
    int batchSave(List<PointForResultReport> pointForResultReports);

}
