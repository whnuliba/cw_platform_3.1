package com.chr.schedule.service;

import com.chr.base.BaseService;
import com.chr.common.Request;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.schedule.entity.ReportBizTypeDto;
import com.chr.schedule.entity.ReportExport;
import com.chr.schedule.entity.ReportMeta;
import com.chr.schedule.entity.ReportScript;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @Class ReportMetaService
 * @author: wanghao
 * @Date:2022/3/7 14:24
 * @Version 1.0
 */
public interface ReportMetaService extends BaseService<ReportMeta> {
    int updateScript(String scripts,String dsText,String id);
    public ReportMeta getScriptById(String data);
    Page<Map<String,Object>> dbData(ReportScript script);
    List<ReportMeta> queryByAll();
    void export(ReportExport export, HttpServletResponse response);
    List<ReportBizTypeDto> queryBizTypes();
    List<ReportMeta> queryByBizType(String bizType);
    List<ReportMeta> queryByBizTypeAndCode(String bizType,String bizCode);
    public Page<Map<String, Object>> dbDataInfluxDBV1(ReportScript script, ReportMeta reportMeta);
    void exportInfluxDB_v1(ReportExport export, ReportMeta reportMeta, HttpServletResponse response);

}
