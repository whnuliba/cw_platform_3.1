package com.chr.schedule.controller;

import com.chr.base.BaseController;
import com.chr.common.CurrentUserHolder;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.utils.LogUtils;
import com.chr.schedule.dto.ReportMetaBizCodeDto;
import com.chr.schedule.entity.ReportBizTypeDto;
import com.chr.schedule.entity.ReportExport;
import com.chr.schedule.entity.ReportMeta;
import com.chr.schedule.entity.ReportScript;
import com.chr.schedule.service.ReportMetaService;
import com.chr.sso.SysParameterDts;
import com.chr.sso.annotation.Anonymous;
import com.chr.sso.utils.SysUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.LinkedList;
import java.util.List;

/**
 * @Class ReportMetaController
 * @author: wanghao
 * @Date:2022/3/7 14:27
 * @Version 1.0
 */
@RestController
@RequestMapping("external")
public class ReportMetaController  extends BaseController<ReportMetaService, ReportMeta> {
    @Autowired
    private ReportMetaService reportMetaService;
    private static String REPORT = "REPORT";
    private static String WAIT_CAPACITY_KEY = "EXPORT_CAPACITY";
    private static String WAIT_QUERY_CAPACITY_KEY = "QUERY_CAPACITY";
    private static List<String> blockingQueue = new LinkedList<>();
    private static List<String> queryBlockingQueue = new LinkedList<>();
    @Override
    protected ReportMetaService service() {
        return reportMetaService;
    }
    @PostMapping("save-script")
    public ResponseEntity updateScript(@RequestBody  Request<ReportMeta> data){
        if(!Request.isRequest(data)){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
       return ResponseEntity.success(reportMetaService.updateScript(data.getData().getScripts(),data.getData().getDsText(),data.getData().getId()));
    }
    @PostMapping("query-script")
    public ResponseEntity getScriptById( @RequestBody Request<String> data){
        if(!Request.isRequest(data)){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(reportMetaService.getScriptById(data.getData()));
    }
    @PostMapping("guest/all-report")
    public ResponseEntity queryByAll(){
        return ResponseEntity.success(reportMetaService.queryByAll());
    }
    @Anonymous
    @PostMapping("report-data")
    public ResponseEntity reportData(@RequestBody Request<ReportScript> data){
        if(!Request.isRequest(data)){
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        }
        Object o = CurrentUserHolder.getCurrentUser();
        String id = data.getData().getId()+"|"+Thread.currentThread().getId();
        if(o!=null){
            id = id+"|"+o;
        }
        int capacity = 5;
        SysParameterDts parameterDts = SysUtils.getSysParamValue(REPORT,WAIT_QUERY_CAPACITY_KEY);
        String capacityStr = "5";
        if(parameterDts!=null){

            capacityStr = parameterDts.getParamValue();
        }
        //redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+REPORT,WAIT_QUERY_CAPACITY_KEY);
        try {
            if(capacityStr!=null){
                capacity = Integer.parseInt(capacityStr.toString());
            }
        }catch (Exception ex){
            capacity = 5;
        }
        if(queryBlockingQueue.size()>capacity){
            String msg = "01: The server is busy,please wait and retry,the current waiting queue is full["+String.join(",",queryBlockingQueue)+"]";
            LogUtils.getInstance(this.getClass()).error(msg);
            throw new BussinessException("01: The server is busy,please wait and retry,the current waiting queue is full");
        }
        try {
            queryBlockingQueue.add(id);
            return ResponseEntity.success(reportMetaService.dbData(data.getData()));
        }
        catch (Exception ex){
            throw new BussinessException(ex.getMessage());
        }
        finally{
            queryBlockingQueue.remove(id);
        }
    }

    @Anonymous
    @PostMapping("report-export")
    public void export(@RequestBody Request<ReportExport> data, HttpServletResponse response){
        if(!Request.isRequest(data)){
           throw  new BussinessException(ErrorCode.PARAMETER_NULL);
        }
        Object o = CurrentUserHolder.getCurrentUser();
        String id = data.getData().getId();
        if(o!=null){
            id = id+"|"+o;
        }
        int capacity = 5;
        //Object capacityStr = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+REPORT,WAIT_CAPACITY_KEY);
        SysParameterDts parameterDts = SysUtils.getSysParamValue(REPORT,WAIT_CAPACITY_KEY);
        String capacityStr = "5";
        if(parameterDts!=null){

            capacityStr = parameterDts.getParamValue();
        }
        try {
            if(capacityStr!=null){
                capacity = Integer.parseInt(capacityStr.toString());
            }
        }catch (Exception ex){
            capacity = 5;
        }
        if(blockingQueue.size()>capacity){
            String msg = "01: The server is busy,please wait and retry,the current waiting queue is full["+String.join(",",blockingQueue)+"]";
            LogUtils.getInstance(this.getClass()).error(msg);
            throw new BussinessException("01: The server is busy,please wait and retry,the current waiting queue is full");
        }
        try {
            blockingQueue.add(id);
            reportMetaService.export(data.getData(),response);
        }
        catch (Exception ex){
            throw new BussinessException(ex.getMessage());
        }
        finally{
            blockingQueue.remove(id);
        }
    }

    @PostMapping("guest/biz-types")
    public ResponseEntity queryBizTypes(){
       return ResponseEntity.success(reportMetaService.queryBizTypes());
    }
    @PostMapping("guest/biz-id")
    public ResponseEntity queryByBizType(@RequestBody Request<String> data){
        if(!Request.isRequest(data)){
            throw  new BussinessException(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(reportMetaService.queryByBizType(data.getData()));
    }
    @PostMapping("guest/biz-type-code")
    public ResponseEntity getScriptByCode(@RequestBody Request<ReportMetaBizCodeDto> data){
        if(!Request.isRequest(data)){
            throw  new BussinessException(ErrorCode.PARAMETER_NULL);
        }
        if(!StringUtil.isNoneEmpty(data.getData().getBizCode()) || !StringUtil.isNoneEmpty(data.getData().getBizType())){
            throw  new BussinessException(ErrorCode.PARAMETER_NULL);
        }
        return ResponseEntity.success(reportMetaService.queryByBizTypeAndCode(data.getData().getBizType(),data.getData().getBizCode()));
    }
}
