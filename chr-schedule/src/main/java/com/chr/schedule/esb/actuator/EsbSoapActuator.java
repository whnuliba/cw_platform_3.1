package com.chr.schedule.esb.actuator;

import com.alibaba.fastjson.JSON;
import com.chr.common.ParamsUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.ESBException;
import com.chr.common.result.Result;
import com.chr.communication.http.HttpUtil;
import com.chr.schedule.esb.EsbTask;
import com.chr.schedule.esb.utils.EsbMapperUtils;
import com.chr.webservice.client.SoapClient;
import com.chr.webservice.client.WebserviceInfo;
import com.chr.webservice.client.WebserviceParams;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @description: some desc
 * @className EsbSoapActutor
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/5 9:18
 * soap:{"url:",soapxml:'',timeout:,args:"","key":""}
 */
public class EsbSoapActuator implements EsbActuator {

    @Override
    public Object processor(EsbTask task, Map<String, Object> conf, Map<String, Object> data) throws Exception {
        //
        if(conf==null)
            return null;
        Object args = conf.containsKey("args")?conf.get("args"):null;
        Object headers = conf.containsKey("headers")?conf.get("headers"):new LinkedHashMap<>();
        List<String> paramNames = conf.containsKey("paramNames")? (List<String>) conf.get("paramNames") :new ArrayList<>();
        List<Object> values = conf.containsKey("values")? (List<Object>) conf.get("values") :new ArrayList<>();
        String soapxml = conf.containsKey("soapxml")? (String) conf.get("soapxml") :"";
        Integer timeout = conf.containsKey("timeout")? (Integer) conf.get("timeout") :0;
        String url = conf.containsKey("url")? (String) conf.get("url") :"";
        String key = conf.containsKey("key")? (String) conf.get("key") :"";
        String targetNamespace = conf.containsKey("targetNamespace")? (String) conf.get("targetNamespace") :"";
        String serverName = conf.containsKey("serverName")? (String) conf.get("serverName") :"";
        String wsdl = conf.containsKey("wsdl")? (String) conf.get("wsdl") :"";
        Boolean notXml = conf.containsKey("notXml")? (Boolean) conf.get("notXml") :false;
        Boolean async = conf.containsKey("async")? (Boolean) conf.get("async") :false;

        String methodName = conf.containsKey("methodName")? (String) conf.get("methodName") :"";
        ObjectMapper mapper = new ObjectMapper();
        Map<String,Object> _map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX+task.getId());
        if(_map==null)
            data.put(GLOBAL_TASK_PREFIX+task.getId(),new LinkedHashMap<>());
        _map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX+task.getId());
        if(notXml){
            WebserviceInfo webserviceInfo = new WebserviceInfo();
            webserviceInfo.setMethodName(methodName);
            webserviceInfo.setServerName(serverName);
            webserviceInfo.setWsdl(wsdl);
            webserviceInfo.setTargetNamespace(targetNamespace);
            List<WebserviceParams> params = new ArrayList<>();

            if(paramNames!=null)

                paramNames.forEach(c->{
                    WebserviceParams param = new WebserviceParams();
                    param.setParamName(c);
                    params.add(param);
                });

            List<String> vals = new ArrayList<>();
            if(values!=null)
                values.forEach(c->{
                    if(c instanceof String || c instanceof Number || c instanceof Boolean)
                        vals.add(c.toString());
                    else
                    {
                        if(c instanceof Map)
                        {
                            EsbMapperUtils.getMapValue((Map<String, Object>) c,data,"");
                            vals.add(JSON.toJSONString(c));
                        }else{
                            List<Object> _innerData = new ArrayList<>();
                            if(c instanceof List){
                                ((List<Object>) c).forEach(item->{
                                    if(item instanceof String || item instanceof Number ||  item instanceof Boolean)
                                    {
                                        if(ParamsUtils.isRefArg(item.toString(),null)){
                                            _innerData.add(EsbMapperUtils.getValue(data,ParamsUtils.getArgStr(item.toString(),null),"",false));
                                        }
                                    }
                                    if(item instanceof Map){
                                        EsbMapperUtils.getMapValue((Map<String, Object>) item,data,"");
                                        _innerData.add(item);
                                    }
                                });
                            }
                            vals.add(JSON.toJSONString(_innerData));
                        }

                    }
                });

            webserviceInfo.setParams(params);
            Object o =  SoapClient.invoke(webserviceInfo,vals.toArray());
            if(!StringUtil.isNoneEmpty(key))
                key = "soapResult";
            try {
                Object obj = mapper.readValue(o.toString(),Object.class);
                _map.put(GLOBAL_TASK_PREFIX+key,obj);
            }catch (Exception ex){
                _map.put(GLOBAL_TASK_PREFIX+key,o);
            }
            return Result.ok(true);
        }

        if(!StringUtil.isNoneEmpty(url))
            throw new ESBException("url不能为空");
        String _xml = "";
        if(StringUtil.isNoneEmpty(soapxml)){
            _xml =  ParamsUtils.parseArgsProperties(soapxml,data,(m,s)->{
               return  EsbMapperUtils.getValue(m,s,"",false);
            });
        }
        String resp ="";
        if(!async){
            resp = HttpUtil.doSoapXml(url,_xml, (Map<String, String>) headers,timeout);
        }else {
            HttpUtil.doSoapXmlAsync(url,_xml, (Map<String, String>) headers,timeout,null);
        }
        if(!StringUtil.isNoneEmpty(resp))
            return Result.ok(true);
        if(!StringUtil.isNoneEmpty(key))
            key = "soapResult";
        try {
             Object obj = mapper.readValue(resp,Object.class);
            _map.put(GLOBAL_TASK_PREFIX+key,obj);
        }catch (Exception ex){
            _map.put(GLOBAL_TASK_PREFIX+key,resp);
        }
        return Result.ok(true);
    }
}
