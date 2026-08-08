package com.chr.schedule.entity;

import com.chr.common.StringUtil;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Class ReportExport
 * @author: wanghao
 * @Date:2022/3/9 18:31
 * @Version 1.0
 */
@Data
public class ReportExport extends ReportScript{

    //private String dataType; //""

    private int exportRow;
    private Map<String,String> fields;
    private String exportType;

    public Map<String, String> getFields() {
        return fields;
    }

    public void setFields(Map<String, String> fields) {
        this.fields = fields;
    }

    public String getExportType() {
        return !StringUtil.isNoneEmpty(exportType)?"csv":exportType;
    }

    public void setExportType(String exportType) {
        this.exportType = exportType;
    }

    public int getExportRow() {
        if(exportRow==0)
            return 1000;
        return exportRow;
    }

    public void setExportRow(int exportRow) {
        this.exportRow = exportRow;
    }
}
