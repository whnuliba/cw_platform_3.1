package com.chr.project.square.task.service;

import com.chr.project.square.task.entity.ChargeResultReport;

import java.util.List;

public interface ChargeResultReportService {
    int batchSave(List<ChargeResultReport> chargeResultReport);
}
