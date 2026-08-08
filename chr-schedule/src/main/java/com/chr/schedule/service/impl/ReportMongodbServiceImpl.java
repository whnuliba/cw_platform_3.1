package com.chr.schedule.service.impl;

import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.utils.LogUtils;
import com.chr.data.mongodb.MdLogic;
import com.chr.data.mongodb.MdPages;
import com.chr.data.mongodb.MdQuery;
import com.chr.data.mongodb.MongodbMultClient;
import com.chr.jdbc.ObjectBound;
import com.chr.mongodb.CustomMongodbFactory;
import com.chr.schedule.entity.ReportExport;
import com.chr.schedule.entity.ReportMeta;
import com.chr.schedule.entity.ReportScript;
import com.chr.schedule.service.ReportMongodbService;
import org.springframework.data.util.CloseableIterator;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
public class ReportMongodbServiceImpl  implements ReportMongodbService {

    public void condMapper(MdQuery mdQuery){
        switch (mdQuery.getCond()){
            case "like":
            case "%like":
            case "like%":
                mdQuery.setRegex(mdQuery.getValue()!=null?mdQuery.getValue().toString():null);
                break;
            case ">=":
                mdQuery.setCond(MdLogic.gte);
                break;
            case ">":
                mdQuery.setCond(MdLogic.gt);
                break;
            case "<":
                mdQuery.setCond(MdLogic.lt);
                break;
            case "<=":
                mdQuery.setCond(MdLogic.lt);
                break;
        }
    }
    @Override
    public MdPages<Map<String, Object>> dbData(ReportScript script, ReportMeta reportMeta) {
        List<MdQuery> mdQueryList = script.getWhereis();
        mdQueryList.forEach(c->condMapper(c));
        MdPages<List<MdQuery>> mdPages = new MdPages<>();
        mdPages.setCollectionName(script.getCollectionName());
        mdPages.setAsc(script.isAsc());
        mdPages.setField(script.getOrderBy());
        mdPages.setPageSize(script.getPageSize());
        mdPages.setCurrent(script.getCurrent());
        mdPages.setRequestData(mdQueryList);

//        Query s = new Query();
//        Criteria criteria = new Criteria();
//        criteria.andOperator(Criteria.where("bizCode").is("SOC_RESULT"));
//        s.addCriteria(criteria);
//        // List<Map> a = mongoTemplate.find(s,Map.class,"InterfaceLog");
//        List<Map> b =  CustomMongodbFactory.getMongoTemplate(reportMeta.getDsUrl()).find(s,Map.class,"InterfaceLog");
//        System.out.println(b);
        return MongodbMultClient.query(mdPages,Map.class,CustomMongodbFactory.getMongoTemplate(reportMeta.getDsUrl()));

    }

    @Override
    public void export(ReportExport export, ReportMeta reportMeta, HttpServletResponse response) {

        export.setCurrent(1);
        export.setPageSize(export.getExportRow());
        List<MdQuery> mdQueryList = export.getWhereis();
        mdQueryList.forEach(c->condMapper(c));
        MdPages<List<MdQuery>> mdPages = new MdPages<>();
        mdPages.setCollectionName(export.getCollectionName());
        mdPages.setAsc(export.isAsc());
        mdPages.setField(export.getOrderBy());
        mdPages.setPageSize(export.getPageSize());
        mdPages.setCurrent(export.getCurrent());
        mdPages.setRequestData(mdQueryList);
        /**
         * 此处判断是走引用参数还是走拼接参数
         */
        String url =reportMeta.getDsUrl();
        String db = reportMeta.getDsDriver();
        String username = reportMeta.getDsUser();
        String password = reportMeta.getDsPwd();
        if(!StringUtil.isNoneEmpty(url) ||!StringUtil.isNoneEmpty(db)
                ||!StringUtil.isNoneEmpty(username) ||!StringUtil.isNoneEmpty(password))
            throw new BussinessException("没有配置influxDB_v1的链接信息");
        OutputStream outputStream = null;
        try {
            setHeaders(export.getExportType(),reportMeta.getBizName(),response);
            outputStream = response.getOutputStream();
            MdPages mdPages1 =  MongodbMultClient.query(mdPages,Map.class,CustomMongodbFactory.getMongoTemplate(reportMeta.getDsUrl()));

            List<Map<String, Object>> lst = new ArrayList<>();
            if(mdPages1.getData()!=null && mdPages1.getData().size()>0)
                lst =mdPages1.getData();
            String type = !StringUtil.isNoneEmpty(export.getExportType())?"csv":export.getExportType();
            if("csv".equals(type.toLowerCase()))
                ObjectBound.resolveMap(lst,export.getFields(),outputStream);
            else if("xlsx".equals(type.toLowerCase()))
                ObjectBound.exportMapXlsx(lst,export.getFields(),outputStream);
            else if("xls".equals(type.toLowerCase()))
                ObjectBound.exportMapXls(lst,export.getFields(),outputStream);
            else ObjectBound.resolveMap(lst,export.getFields(),outputStream);
        } catch (IOException e) {
            LogUtils.getInstance(this.getClass()).error("报表执行错误{}",e);
            throw new BussinessException("报表执行错误{}",e);
        }

        return;
    }
    @Override
    public void exportStream(ReportExport export, ReportMeta reportMeta, HttpServletResponse response) {

        export.setCurrent(1);
        export.setPageSize(export.getExportRow());
        List<MdQuery> mdQueryList = export.getWhereis();
        mdQueryList.forEach(c->condMapper(c));
        MdPages<List<MdQuery>> mdPages = new MdPages<>();
        mdPages.setCollectionName(export.getCollectionName());
        mdPages.setAsc(export.isAsc());
        mdPages.setField(export.getOrderBy());
        mdPages.setPageSize(export.getPageSize());
        mdPages.setCurrent(export.getCurrent());
        mdPages.setRequestData(mdQueryList);
        /**
         * 此处判断是走引用参数还是走拼接参数
         */
        String url =reportMeta.getDsUrl();
        String db = reportMeta.getDsDriver();
        String username = reportMeta.getDsUser();
        String password = reportMeta.getDsPwd();
        if(!StringUtil.isNoneEmpty(url) ||!StringUtil.isNoneEmpty(db)
                ||!StringUtil.isNoneEmpty(username) ||!StringUtil.isNoneEmpty(password))
            throw new BussinessException("没有配置influxDB_v1的链接信息");
        OutputStream outputStream = null;
        try {
            setHeaders(export.getExportType(),reportMeta.getBizName(),response);
            outputStream = response.getOutputStream();
            try(CloseableIterator<Map> mdPages1 =  MongodbMultClient.getStream(mdPages,Map.class,CustomMongodbFactory.getMongoTemplate(reportMeta.getDsUrl()))){
                String type = !StringUtil.isNoneEmpty(export.getExportType())?"csv":export.getExportType();
                if("csv".equals(type.toLowerCase()))
                    ObjectBound.resolveMapByStream(mdPages1.stream(),export.getFields(),outputStream);
                else if("xlsx".equals(type.toLowerCase()))
                    ObjectBound.exportMapXlsxByStream(mdPages1.stream(),export.getFields(),outputStream);
                else if("xls".equals(type.toLowerCase()))
                    ObjectBound.exportMapXlsByStream(mdPages1.stream(),export.getFields(),outputStream);
                else ObjectBound.resolveMapByStream(mdPages1.stream(),export.getFields(),outputStream);
            }
        } catch (IOException e) {
            LogUtils.getInstance(this.getClass()).error("报表执行错误{}",e);
            throw new BussinessException("报表执行错误{}",e);
        }

        return;
    }
    private void setHeaders(String type,String fileName,HttpServletResponse response) throws UnsupportedEncodingException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String fn ="";
        // 读取字符编码
        String utf = "UTF-8";
        if(!StringUtil.isNoneEmpty(type))
            type = "csv";
        // 设置响应
        if("csv".equals(type.toLowerCase())){
            fn= fileName+ "_"+sdf.format(new Date()) + ".csv";
            response.setContentType("application/msexcel;charset=UTF-8");
        }

        else if("xlsx".equals(type.toLowerCase())){
            fn= fileName+ "_"+sdf.format(new Date()) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");
        }
        else if("xls".equals(type.toLowerCase())){
            fn= fileName+ "_"+sdf.format(new Date()) + ".xls";
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
        }
        else{
            fn= fileName+ "_"+sdf.format(new Date()) + ".csv";
            response.setContentType("application/msexcel;charset=UTF-8");
        }
        //response.setContentType("application/msexcel;charset=UTF-8");
        response.setCharacterEncoding(utf);
        response.setHeader("Pragma", "public");
        response.setHeader("Cache-Control", "max-age=30");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fn, utf));

    }
}
