package com.chr.schedule.service.impl;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.fastjson.JSON;
import com.chr.base.BaseServiceImpl;
import com.chr.common.ParamsUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.utils.LogUtils;
import com.chr.influx.InfluxConnection;
import com.chr.influx.InfluxConnectionImpl;
import com.chr.influx.InfluxStatement;
import com.chr.influx.InfluxStatementImpl;
import com.chr.jdbc.DbHandler;
import com.chr.jdbc.DbUtil;
import com.chr.jdbc.InitConnection;
import com.chr.jdbc.ObjectBound;
import com.chr.multds.dynamic.DataSource;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.chr.schedule.Constant;
import com.chr.schedule.entity.ReportBizTypeDto;
import com.chr.schedule.entity.ReportExport;
import com.chr.schedule.entity.ReportMeta;
import com.chr.schedule.entity.ReportScript;
import com.chr.schedule.mapper.ReportMetaMapper;
import com.chr.schedule.service.ReportMetaService;
import com.chr.schedule.service.ReportMongodbService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Class ReportMetaServiceImpl
 * @author: wanghao
 * @Date:2022/3/7 14:24
 * @Version 1.0
 */
@Service
public class ReportMetaServiceImpl extends BaseServiceImpl<ReportMetaMapper, ReportMeta> implements ReportMetaService {
    private static String [] keys = {"DROP "," DROP ","DELETE "," DELETE ","TRUNCATE "," TRUNCATE ","CREATE "," CREATE "};
    @Autowired
    private ReportMetaMapper reportMetaMapper;
    @Override
    protected ReportMetaMapper mapper() {
        return reportMetaMapper;
    }
    @Autowired
    javax.sql.DataSource dataSource;
    @Autowired
    DynamicRoutingDataSource dynamicRoutingDataSource;

    @Autowired
    private ReportMongodbService reportMongodbService;
    @Override
    protected ReportMeta defaultModel() {
        return new ReportMeta();
    }

    @Override
    
    public Page<ReportMeta> getPages(Page<ReportMeta> page) {
        return super.getPages(page);
    }

    @Override
    
    public int del(String Id) {
        return super.del(Id);
    }

    @Override
    
    public int save(ReportMeta reportMeta) {
        return super.save(reportMeta);
    }
    @Override
    
    public int edit(ReportMeta reportMeta) {
        return super.edit(reportMeta);
    }
    @Override
    
    public int updateScript(String scripts,String dsText,String id){
        return reportMetaMapper.updateScript(scripts,dsText,id);
    }

    @Override
    
    public ReportMeta getScriptById(String data) {
        return reportMetaMapper.selectByPrimaryKey(data);
    }

    @Override
    
    public Page<Map<String, Object>> dbData(ReportScript script){
        ReportMeta reportMeta = reportMetaMapper.selectByPrimaryKey(script.getId());
        if(null ==reportMeta)
            throw new BussinessException("没有找到对应的报表模板");
        if(!StringUtil.isNoneEmpty(reportMeta.getDsText())){
            throw new BussinessException("没有配置数据源脚本");
        }
        if(reportMeta.getDsType() ==null || reportMeta.getDsType().intValue()==Constant.DsTypes.INFLUXDB_V1.getValue()){
           return dbDataInfluxDBV1(script,reportMeta);
        }
        else if(reportMeta.getDsType() ==null || reportMeta.getDsType().intValue()==Constant.DsTypes.MONGO.getValue())
        {
            return reportMongodbService.dbData(script,reportMeta);
        }
        Map<String,String> dsTextMap = JSON.parseObject(reportMeta.getDsText(),Map.class);
        if(!dsTextMap.containsKey("sql") || !dsTextMap.containsKey("totalSql")
           || !StringUtil.isNoneEmpty(dsTextMap.get("sql")) || !StringUtil.isNoneEmpty(dsTextMap.get("totalSql"))
        ){
            throw new BussinessException("没有配置数据源脚本");
        }
        //判断是否包含关键字
        if(!isNotContainsKey(dsTextMap.get("sql"))){
            throw new BussinessException("数据源脚本不能包含DCL定义关键字");
        }
        if(!isNotContainsKey(dsTextMap.get("totalSql"))){
            throw new BussinessException("数据源脚本不能包含DCL定义关键字");
        }
        script.setSql(dsTextMap.get("sql"));
        script.setTotalSql(dsTextMap.get("totalSql"));
        parsingSql(script);
        DbHandler dbHandler = DbUtil.getDbHandler();
        Object [] objects = null;
        if(script.getArgs()!=null)
            objects = script.getArgs().toArray();
        /**
         * 此处判断是走引用参数还是走拼接参数
         */
        Connection connection = null;
        //判断是走原生JDBC连接还是直接走连接池
        if(reportMeta.getDsType() ==null || reportMeta.getDsType().intValue()==Constant.DsTypes.CONN.getValue()){
            if(!StringUtil.isNoneEmpty(reportMeta.getDsDriver())||!StringUtil.isNoneEmpty(reportMeta.getDsUrl())||!StringUtil.isNoneEmpty(reportMeta.getDsUser())||!StringUtil.isNoneEmpty(reportMeta.getDsPwd()))
                throw new BussinessException("没有找到对应的报表模板的连接信息");
            connection =  InitConnection.getConnection(reportMeta.getDsDriver(),reportMeta.getDsUrl(),reportMeta.getDsUser(),reportMeta.getDsPwd());
        }
        else if(reportMeta.getDsType().intValue()==Constant.DsTypes.POOL.getValue()){
            if(!StringUtil.isNoneEmpty(reportMeta.getDsUrl()))
                throw new BussinessException("没有找到对应的报表模板的连接信息");
            String _dataSource = reportMeta.getDsUrl();
            String dyd = script.getDynamicDataSource();
            if(StringUtil.isNoneEmpty(dyd)){
                try {
                    dyd = ParamsUtils.analyProperties(dyd,script.getProperties());
                    _dataSource = dyd;
                } catch (Exception exception) {
                    throw  new BussinessException("指定的连接池无效，请检查|"+exception.getMessage());
                }
            }
            DruidDataSource druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getResolvedDataSources().get(_dataSource);
            if(druidDataSource==null || druidDataSource.isClosed()){
                druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getExtDataSource().get(_dataSource);
            }
            if(druidDataSource==null){
                throw  new BussinessException("指定的连接池无效，请检查");
            }
            try {
                connection=druidDataSource.getConnection();
            } catch (SQLException throwables) {
                throw new BussinessException("指定的连接池无效，请检查,可能是连接已经失效"+throwables.getMessage());
            }
        }else{
            throw  new BussinessException("指定的数据源方式无效，请检查配置文件的dsType");
        }
        if(connection==null)
            throw new BussinessException("获取连接失败，或者当前连接不存在");
        if(script.getParamType()== Constant.ParamTypes.REF.getValue()){
            Map<String,Object> totalMap = null;
            Map<String,Object> sqlMap = null;
            try {
                totalMap = ParamsUtils.analySql(script.getTotalSql(),script.getParameters());
                sqlMap = ParamsUtils.analySql(script.getSql(),script.getParameters());
                if(totalMap.containsKey("params") && null !=totalMap.get("params"))
                    objects = ((ArrayList<Object>)totalMap.get("params")).toArray();
                int count = dbHandler.countQuery(connection,totalMap.get("sql").toString(),objects);
                if(sqlMap.containsKey("params") && null !=sqlMap.get("params"))
                    objects = ((ArrayList<Object>)sqlMap.get("params")).toArray();
                List<Map<String, Object>> lst = dbHandler.executeQuery(connection,sqlMap.get("sql").toString(),objects);
                return  Page.getPage(lst,count);
            } catch (IOException e) {
                LogUtils.getInstance(this.getClass()).error("报表执行错误{}",e);
                throw new BussinessException("报表执行错误{}",e);
            }finally {
                dbHandler.close(connection);
            }
        }
        try {
            int count = dbHandler.countQuery(connection,script.getTotalSql(),objects);
            List<Map<String, Object>> lst = dbHandler.executeQuery(connection,script.getSql(),objects);
            return Page.getPage(lst,count);
        }finally {
            dbHandler.close(connection);
        }
    }
    @Override
    
    public List<ReportMeta> queryByAll(){
        return reportMetaMapper.queryByAll();
    }

    @Override
    
    public void export(ReportExport script, HttpServletResponse response){
        ReportMeta reportMeta = reportMetaMapper.selectByPrimaryKey(script.getId());
        if(null ==reportMeta)
            throw new BussinessException("没有找到对应的报表模板");
        if(!StringUtil.isNoneEmpty(reportMeta.getDsText())){
            throw new BussinessException("没有配置数据源脚本");
        }
        if(reportMeta.getDsType() ==null || reportMeta.getDsType().intValue()==Constant.DsTypes.INFLUXDB_V1.getValue()){
            exportInfluxDB_v1(script,reportMeta,response);
            return;
        }
        else if(reportMeta.getDsType() ==null || reportMeta.getDsType().intValue()==Constant.DsTypes.MONGO.getValue())
        {
             reportMongodbService.export(script,reportMeta,response);
             return;
        }
        Map<String,String> dsTextMap = JSON.parseObject(reportMeta.getDsText(),Map.class);
        if(!dsTextMap.containsKey("sql") || !dsTextMap.containsKey("totalSql")
                || !StringUtil.isNoneEmpty(dsTextMap.get("sql")) || !StringUtil.isNoneEmpty(dsTextMap.get("totalSql"))
        ){
            throw new BussinessException("没有配置数据源脚本");
        }
        //判断是否包含关键字
        if(!isNotContainsKey(dsTextMap.get("sql"))){
            throw new BussinessException("数据源脚本不能包含DCL定义关键字");
        }
        if(!isNotContainsKey(dsTextMap.get("totalSql"))){
            throw new BussinessException("数据源脚本不能包含DCL定义关键字");
        }
        script.setSql(dsTextMap.get("sql"));
        script.setTotalSql(dsTextMap.get("totalSql"));

        script.setCurrent(1);
        script.setPageSize(script.getExportRow());
        parsingSql(script);
        //设置头信息

        Connection connection = null;
         //判断是走原生JDBC连接还是直接走连接池
        if(reportMeta.getDsType() ==null || reportMeta.getDsType().intValue()==Constant.DsTypes.CONN.getValue()) {
            if(!StringUtil.isNoneEmpty(reportMeta.getDsDriver())||!StringUtil.isNoneEmpty(reportMeta.getDsUrl())||!StringUtil.isNoneEmpty(reportMeta.getDsUser())||!StringUtil.isNoneEmpty(reportMeta.getDsPwd()))
                throw new BussinessException("没有找到对应的报表模板的连接信息");
            connection = InitConnection.getConnection(reportMeta.getDsDriver(), reportMeta.getDsUrl(), reportMeta.getDsUser(), reportMeta.getDsPwd());
        }
        else if(reportMeta.getDsType().intValue()==Constant.DsTypes.POOL.getValue()){
            if(!StringUtil.isNoneEmpty(reportMeta.getDsUrl()))
                throw new BussinessException("没有找到对应的报表模板的连接信息");
            String _dataSource = reportMeta.getDsUrl();
            String dyd = script.getDynamicDataSource();
            if(StringUtil.isNoneEmpty(dyd)){
                try {
                    dyd = ParamsUtils.analyProperties(dyd,script.getProperties());
                    _dataSource = dyd;
                } catch (Exception exception) {
                    throw  new BussinessException("指定的连接池无效，请检查|"+exception.getMessage());
                }
            }
            DruidDataSource druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getResolvedDataSources().get(_dataSource);
            if(druidDataSource==null || druidDataSource.isClosed()){
                druidDataSource = (DruidDataSource) dynamicRoutingDataSource.getExtDataSource().get(_dataSource);
            }
            if(druidDataSource==null){
                throw  new BussinessException("指定的连接池无效，请检查");
            }
            try {
                connection=druidDataSource.getConnection();
            } catch (SQLException throwables) {
                throw new BussinessException("指定的连接池无效，请检查,可能是连接已经失效"+throwables.getMessage());
            }
        }else{
            throw  new BussinessException("指定的数据源方式无效，请检查配置文件的dsType");
        }
        if(connection==null)
            throw new BussinessException("获取连接失败，或者当前连接不存在");
        DbHandler dbHandler = DbUtil.getDbHandler();
        Object [] objects = null;
        if(script.getArgs()!=null)
            objects = script.getArgs().toArray();

        try {
            if(script.getParamType()== Constant.ParamTypes.REF.getValue()){
                Map<String,Object> sqlMap = ParamsUtils.analySql(script.getSql(),script.getParameters());
                if(sqlMap.containsKey("params") && null !=sqlMap.get("params"))
                    objects = ((ArrayList<Object>)sqlMap.get("params")).toArray();
                script.setSql(sqlMap.get("sql").toString());
            }
            String type = !StringUtil.isNoneEmpty(script.getExportType())?"csv":script.getExportType();
            setHeaders(type,reportMeta.getBizName(),response);
            //int count = dbHandler.countQuery(connection,script.getTotalSql(),objects);
            OutputStream outputStream  = response.getOutputStream();
            dbHandler.executeQueryExport(type,connection,script.getSql(),script.getFields(),outputStream,objects);
        } catch (IOException e) {
            LogUtils.getInstance(this.getClass()).error("报表执行错误{}",e);
            throw new BussinessException("报表执行错误{}",e);
        }finally {
            dbHandler.close(connection);
        }

    }

    @Override
    
    public List<ReportBizTypeDto> queryBizTypes() {
        return reportMetaMapper.queryBizTypes();
    }

    @Override
    
    public List<ReportMeta> queryByBizType(String bizType) {
        return reportMetaMapper.queryByBizType(bizType);
    }

    @Override
    
    public List<ReportMeta> queryByBizTypeAndCode(String bizType, String bizCode) {
        return reportMetaMapper.queryByBizTypeAndCode(bizType,bizCode);
    }

    @Override
    public Page<Map<String, Object>> dbDataInfluxDBV1(ReportScript script, ReportMeta reportMeta) {
        if(null ==reportMeta)
            throw new BussinessException("没有找到对应的报表模板");
        if(!StringUtil.isNoneEmpty(reportMeta.getDsText())){
            throw new BussinessException("没有配置数据源脚本");
        }
        Map<String,String> dsTextMap = JSON.parseObject(reportMeta.getDsText(),Map.class);
        if(!dsTextMap.containsKey("sql") || !dsTextMap.containsKey("totalSql")
                || !StringUtil.isNoneEmpty(dsTextMap.get("sql")) || !StringUtil.isNoneEmpty(dsTextMap.get("totalSql"))
        ){
            throw new BussinessException("没有配置数据源脚本");
        }
        //判断是否包含关键字
        if(!isNotContainsKey(dsTextMap.get("sql"))){
            throw new BussinessException("数据源脚本不能包含DCL定义关键字");
        }
        if(!isNotContainsKey(dsTextMap.get("totalSql"))){
            throw new BussinessException("数据源脚本不能包含DCL定义关键字");
        }
        script.setSql(dsTextMap.get("sql"));
        script.setTotalSql(dsTextMap.get("totalSql"));
        parsingSql(script);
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
        InfluxConnection connection = new InfluxConnectionImpl(url,username,password);
        InfluxStatement statement = new InfluxStatementImpl(db,connection);
        Map<String,Object> totalMap = null;
        Map<String,Object> sqlMap = null;
        try {
            if(script.getParamType()== Constant.ParamTypes.REF.getValue()){
                totalMap = ParamsUtils.analyConcatSql(script.getTotalSql(),script.getParameters());
                sqlMap = ParamsUtils.analyConcatSql(script.getSql(),script.getParameters());
            }else {
                totalMap = ParamsUtils.analyConcatSqlNotParam(script.getTotalSql(),script.getArgs());
                sqlMap = ParamsUtils.analyConcatSqlNotParam(script.getSql(),script.getArgs());
            }
        } catch (IOException e) {
            LogUtils.getInstance(this.getClass()).error("报表执行错误{}",e);
            throw new BussinessException("报表执行错误{}",e);
        }
        List<Map<String,Object>> datas = statement.QueryV1(totalMap.get("sql").toString());
        Integer count = 0;
        if(datas!=null && datas.size()>0){
            Map<String,Object> total =datas.get(0);
            Iterator<Map.Entry<String,Object>> iter = total.entrySet().iterator();
            while (iter.hasNext()){
                Map.Entry<String,Object> entry = iter.next();
                String key = entry.getKey();
                Object value = entry.getValue();
                if(!"time".equals(key))
                {
                    count = ((Double)value).intValue();
                    break;
                }
            }
        }
        List<Map<String, Object>> lst = statement.QueryV1(sqlMap.get("sql").toString());
        return  Page.getPage(lst,count);
    }

    @Override
    public void exportInfluxDB_v1(ReportExport script, ReportMeta reportMeta, HttpServletResponse response) {
        Map<String,String> dsTextMap = JSON.parseObject(reportMeta.getDsText(),Map.class);
        if(!dsTextMap.containsKey("sql") || !dsTextMap.containsKey("totalSql")
                || !StringUtil.isNoneEmpty(dsTextMap.get("sql")) || !StringUtil.isNoneEmpty(dsTextMap.get("totalSql"))
        ){
            throw new BussinessException("没有配置数据源脚本");
        }
        //判断是否包含关键字
        if(!isNotContainsKey(dsTextMap.get("sql"))){
            throw new BussinessException("数据源脚本不能包含DCL定义关键字");
        }
        if(!isNotContainsKey(dsTextMap.get("totalSql"))){
            throw new BussinessException("数据源脚本不能包含DCL定义关键字");
        }
        script.setSql(dsTextMap.get("sql"));
        script.setTotalSql(dsTextMap.get("totalSql"));
        parsingSql(script);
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
        InfluxConnection connection = new InfluxConnectionImpl(url,username,password);
        InfluxStatement statement = new InfluxStatementImpl(db,connection);
        Map<String,Object> sqlMap = null;
        try {
            if(script.getParamType()== Constant.ParamTypes.REF.getValue()){
                sqlMap = ParamsUtils.analyConcatSql(script.getSql(),script.getParameters());
            }
            else {
                sqlMap = ParamsUtils.analyConcatSqlNotParam(script.getSql(),script.getArgs());
            }
        } catch (IOException e) {
            LogUtils.getInstance(this.getClass()).error("报表执行错误{}",e);
            throw new BussinessException("报表执行错误{}",e);
        }
        OutputStream outputStream = null;
        try {
            setHeaders(script.getExportType(),reportMeta.getBizName(),response);
            outputStream = response.getOutputStream();
            List<Map<String, Object>> lst = statement.QueryV1(sqlMap.get("sql").toString());
            String type = !StringUtil.isNoneEmpty(script.getExportType())?"csv":script.getExportType();
            if("csv".equals(type.toLowerCase()))
                ObjectBound.resolveMap(lst,outputStream);
            else if("xlsx".equals(type.toLowerCase()))
                ObjectBound.exportMapXlsx(lst,outputStream);
            else if("xls".equals(type.toLowerCase()))
                ObjectBound.exportMapXls(lst,outputStream);
            else ObjectBound.resolveMap(lst,outputStream);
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
    //=========================================私有方法域
    private void parsingSql(ReportScript script){
        if(StringUtil.isNoneEmpty(script.getSql())){
            String pageSizeReg = "#\\{\\s*(pageSize)\\s*\\}";
            String current = "#\\{\\s*(current)\\s*\\}";
            String sql = script.getSql().replaceAll(pageSizeReg,script.getPageSize()+"").replaceAll(current,(script.getCurrent()*script.getPageSize())+"");
            script.setSql(sql);

            if(!StringUtil.isNoneEmpty(script.getWhere())){
                script.setWhere(" ");
            }
            String where = "#\\{\\s*(where)\\s*\\}";
            sql = script.getSql().replaceAll(where,script.getWhere());
            script.setSql(sql);
            sql = script.getTotalSql().replaceAll(where,script.getWhere());
            script.setTotalSql(sql);
        }
    }

    public boolean isNotContainsKey(String sql){
        boolean result = true;
        sql = sql.toUpperCase();
        for (String key : keys){
            if(sql.contains(key)){
                result = false;
                break;
            }
        }
        return result;
    }
}
