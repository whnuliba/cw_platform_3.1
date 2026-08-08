package com.chr.schedule.service;

import com.chr.common.result.Page;
import com.chr.data.mongodb.MdPages;
import com.chr.schedule.entity.ReportExport;
import com.chr.schedule.entity.ReportMeta;
import com.chr.schedule.entity.ReportScript;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

public interface ReportMongodbService {
    MdPages<Map<String,Object>> dbData(ReportScript script, ReportMeta reportMeta);

    void export(ReportExport export, ReportMeta reportMeta, HttpServletResponse response);
    void exportStream(ReportExport export, ReportMeta reportMeta, HttpServletResponse response);

}
