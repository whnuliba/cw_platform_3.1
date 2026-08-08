package com.chr.project.square.task.service;

import com.chr.project.square.task.entity.SubEleResultReport;

import java.util.List;

public interface SubEleResultReportService {
    int batchSave(List<SubEleResultReport> subEleResultReports);
}
