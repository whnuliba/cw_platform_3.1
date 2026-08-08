package com.chr.schedule.esb.xml;

import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.utils.LogUtils;
import com.chr.schedule.esb.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.dom4j.*;

import java.util.*;

/**
 *     private String ticket;
 *     private Map<String,Object> prop;
 *     private EsbReceive receive;
 *     private EsbRequest request;
 *     private EsbResponse response;
 *     private String type;// 注册类型定时任务JOB和ESB
 */
public class EsbXmlConfigurationParser {
    public static RegisterModel  execute(String xmlContent){

        //SAXReader reader = new SAXReader();
        Document document = null;
        RegisterModel registerModel = new RegisterModel();
        try {
            document = DocumentHelper.parseText(xmlContent);
            Element root = document.getRootElement(); // 获取根元素
            //List<Element> elements = root.elements();
            //QName qName = new QName()

            registerModel.setTicket(getTextTrim(root,"ticket"));
            registerModel.setType(getAttributeValue(root,"type"));
            registerModel.setReceive(parseEsbReceive(root));
            registerModel.setProp(parseMap(root,"properties","property","key"));
            registerModel.setRequest(esbRequest(root));
            registerModel.setResponse(response(root));

        } catch (DocumentException e) {
            LogUtils.getInstance(EsbXmlConfigurationParser.class).error("XML解析失败{}",e);
           throw new BussinessException(e.getMessage());
        }
       return registerModel;
    }
    public static EsbReceive parseEsbReceive(Element ele){
        Element receiveElement = ele.element("receive");
        EsbRequest request = new EsbRequest();
        if(request==null)
            return null;
        EsbReceive esbReceive = new EsbReceive();
        esbReceive.setProtocol(getAttributeValue(receiveElement,"protocol"));
        esbReceive.setTasks(esbTasks(receiveElement,"tasks"));
        //处理EsbLog
        esbReceive.setLog(log(receiveElement,"log"));
        esbReceive.setHeaders(parseMapValueString(receiveElement,"headers","header","key"));
        return esbReceive;
    }

    public static EsbRequest esbRequest(Element ele){
        Element element = ele.element("request");
        if(element==null)
            return  null;
        EsbRequest request = new EsbRequest();
        request.setRemoteUrl(getAttributeValue(element,"remoteUrl"));
        request.setAsync(getAttributeBool(element,"async"));
        request.setMethod(getAttributeValue(element,"method"));
        request.setTimeout(getAttributeInt32(element,"timeout"));
        request.setOriginal_args(getAttributeBool(element,"original_args"));
        request.setArgs(parseMap(element,"arguments","argument","key"));
        request.setHeaders(parseMapValueString(element,"headers","header","key"));
        request.setTasks(esbTasks(element,"tasks"));
        request.setArgs(result(element,"arguments"));
        return request;
    }


    public static EsbResponse response(Element ele){
        Element element = ele.element("response");
        if(element==null)
            return null;
        EsbResponse esbResponse = new EsbResponse();
        esbResponse.setReceiveKey(getAttributeValue(ele,"receiveKey"));
        esbResponse.setEl(getAttributeBool(ele,"isExpression"));
        esbResponse.setTasks(esbTasks(element,"tasks"));
        Element elElement = element.element("el");
        if(elElement!=null){
            EsbEl esbEl = new EsbEl();
            esbEl.setVariables(parseMap(elElement,"variables","variable","key"));
            esbEl.setEl(parseMap(elElement,"expressions","expression","key"));
            esbResponse.setExpr(esbEl);
        }
        esbResponse.setResult(result(element,"result"));
        esbResponse.setErrorResult(result(element,"errorResult"));
        return esbResponse;
    }

    public static Object result(Element ele,String tagName){
        Element element = ele.element(tagName);
        if(element==null)
            return null;
        String valueType = getAttributeValue(element,"valueType");
        Object value = null;
        if(valueType==null){
            List<Element> _ele =  element.elements();
            if(_ele.size()>0){
                valueType = _ele.get(0).getName();
            }else{
                valueType = "";
            }
        }
        if("dictionary".equals(valueType.toLowerCase()) ||"dictionaries".equals(valueType.toLowerCase()) ){
            Map<String,Object> dict = parseMap(element,"dictionaries","dictionary","key");
            value =dict;
        }
        else if("array".equals(valueType.toLowerCase())||"arrays".equals(valueType.toLowerCase())){
            value=array(element);
        }
        else{
            value  = convertDataType(element);
        }
        return  value;
    }
    public static Object jsonObject1(Element ele,String tagName){
        Object object = null;
        Element element = ele.element(tagName);
        if(element==null)
            return null;
        ObjectMapper mapper = new ObjectMapper();
        try {
            object = mapper.readValue(getTextTrim(element), Object.class);
        } catch (JsonProcessingException e) {
            LogUtils.getInstance(EsbXmlConfigurationParser.class).error(tagName+"解析错组{}",e);
        }
        return object;
    }
    public static List<EsbTask> esbTasks(Element ele ,String tagName){
        Element taskElement = ele.element(tagName);
        if(taskElement==null) return null;
        List<Element> elements = taskElement.elements("task");
        if(elements==null || elements.size()==0)
            return null;
        Iterator<Element> iterator = elements.iterator();
        List<EsbTask> esbTasks = new ArrayList<>();
        while (iterator.hasNext()){
            EsbTask esbTask = new EsbTask();
            Element element = iterator.next();
            esbTasks.add(esbTask(element));
        }
        return esbTasks;
    }

    public static EsbTask esbTask(Element element){
        EsbTask esbTask = new EsbTask();
        esbTask.setId(getAttributeValue(element,"id"));
        esbTask.setOutput(getAttributeBool(element,"output"));
        esbTask.setSqlType(getAttributeValue(element,"sqlType"));
        esbTask.setArrArgKey(getAttributeValue(element,"arrArgKey"));
        esbTask.setIdType(getAttributeInt32(element,"idType"));
        esbTask.setBatch(getAttributeBool(element,"batch"));
        esbTask.setLogDir(getAttributeValue(element,"logDir"));
        // 处理DBSql部分
        List<Element> dbElements = element.elements("DBSql");
        List<DBSql> dbSqls = new ArrayList<>();

        for (Element dbElement : dbElements){
            String sql = dbElement.getTextTrim();
            DBSql dbSql = new DBSql();
            dbSql.setSql(sql);
            dbSql.setSqlType(getAttributeValue(dbElement,"sqlType"));
            dbSql.setTableName(getAttributeValue(dbElement,"tableName"));
            dbSqls.add(dbSql);
        }
        esbTask.setDbSql(dbSqls);

        //处理Args部分
        esbTask.setArgs(parseMap(element,"arguments","argument","key"));
        //处理tagArgs部分
        esbTask.setTagArgs(parseMap(element,"targetArguments","targetArgument","key"));
        //处理actuator部分
//        List<Element> actuatorElements = element.elements("actuator");
//        if(actuatorElements!=null &&  actuatorElements.size()>0)
//        {
//            Map<String,Object> actuatorMap = new LinkedHashMap<>();
//            Iterator<Element> actuatorIterator = actuatorElements.iterator();
//            while (actuatorIterator.hasNext()){
//                Element actElement = actuatorIterator.next();
//                String key =getAttributeValue(actElement,"key");
//                Object value  = actElement.getData();
//                actuatorMap.put(key,value);
//            }
//            esbTask.setActuator(actuatorMap);
//        }
        esbTask.setActuator(result(element,"actuator"));
        //处理ds部分
        esbTask.setDs(parseDs(element,"datasource"));
        //处理Http部分
        esbTask.setHttp(http(element,"http"));
        return esbTask;
    }

    private static Object convertDataType(Element element){
        String valueType = getAttributeValue(element,"valueType");
        if(!StringUtil.isNoneEmpty(valueType))
            valueType = "String";
        Class<?> clazz = null;
        String value = getTextTrim(element);

        if(TypeConverter.TypeList.contains(valueType)){
            clazz = TypeConverter.TypeMap.get(valueType);
        }else{
            try {
                clazz = Class.forName(valueType);
            } catch (ClassNotFoundException e) {
                clazz = String.class;
            }
        }
        return TypeConverter.convert(value,clazz);
    }
    public static EsbLog log(Element ele ,String tagName){
        Element logElement = ele.element(tagName);
        if(logElement==null)
            return null;
        EsbLog esbLog = new EsbLog();
        esbLog.setLogDir(getAttributeValue(logElement,"logDir"));
        esbLog.setArgs(parseMap(logElement,"arguments","argument","key"));
        esbLog.setDbSql(getTextTrim(logElement,"dbSql"));
        esbLog.setDs(parseDs(logElement,"datasource"));
        return esbLog;
    }
   public static EsbHttp http(Element ele,String http){

        Element element = ele.element(http);
        if(element==null)
            return null;
       EsbHttp esbHttp = new EsbHttp();
       esbHttp.setId(getAttributeValue(element,"id"));
       esbHttp.setArray(getAttributeBool(element,"isArray"));
       esbHttp.setRemoteUrl(getAttributeValue(element,"remoteUrl"));
       esbHttp.setAsync(getAttributeBool(element,"async"));
       esbHttp.setMethod(getAttributeValue(element,"method"));
       esbHttp.setTimeout(getAttributeInt32(element,"timeout"));
       esbHttp.setArrayKey(getAttributeValue(element,"arrayKey"));
       esbHttp.setArgs(parseMap(element,"arguments","argument","key"));
       esbHttp.setHeaders(parseMapValueString(element,"headers","header","key"));
       return esbHttp;
   }


   public static EsbDataSource parseDs(Element element,String ds){
       EsbDataSource esbDataSource = new EsbDataSource();
       Element dsElement = element.element(ds);
       if(dsElement==null)
           return null;
       esbDataSource.setPool(getAttributeBool(dsElement,"pool"));
       esbDataSource.setPoolKey(getAttributeValue(dsElement,"poolKey"));
       esbDataSource.setTableName(getAttributeValue(dsElement,"tableName"));
       esbDataSource.setDatabase(getAttributeValue(dsElement,"database"));
       esbDataSource.setUrl(getTextTrim(dsElement,"url"));
       esbDataSource.setDriver(getTextTrim(dsElement,"driver"));
       esbDataSource.setUser(getTextTrim(dsElement,"user"));
       esbDataSource.setPassword(getTextTrim(dsElement,"password"));
       return esbDataSource;
   }

   public static Map<String,Object> parseMap(Element element,String tagNames,String tagName,String key){
       Element pElement = element.element(tagNames);
       if(pElement==null)
           return new LinkedHashMap<>();
       List<Element> elementList = pElement.elements(tagName);
       if(elementList!=null && elementList.size()>0) {
           Map<String,Object> map = new LinkedHashMap<>();
           Iterator<Element> iterator = elementList.iterator();
           while (iterator.hasNext()){
               Element elementItem = iterator.next();
               String keyValue = getAttributeValue(elementItem,key);
               String valueType = getAttributeValue(elementItem,"valueType");//Array Map String
               if(valueType==null){
                  List<Element> _ele =  elementItem.elements();
                  if(_ele.size()>0){
                      valueType = _ele.get(0).getName();
                  }else{
                      valueType = "";
                  }
               }
               Object value = null;
               if("dictionary".equals(valueType.toLowerCase())||"dictionaries".equals(valueType.toLowerCase())){
                   Map<String,Object> dict = parseMap(elementItem,"dictionaries","dictionary","key");
                   value =dict;
               }
               else if("array".equals(valueType.toLowerCase())||"arrays".equals(valueType.toLowerCase())){
                   value=array(elementItem);
               }
               else{
                  // value  = elementItem.getData();
                   value  = convertDataType(elementItem);

               }
               map.put(keyValue,value);
           }
        return map;
       }
       return new LinkedHashMap<>();
   }

    public static List<Object> array(Element ele){
        List<Object> mapList = new ArrayList<>();
        //获取targetName
        //String targetName = getAttributeValue(ele,"targetName");
        //if(!StringUtil.isNoneEmpty(targetName)){
       // }
        Element arrarElement = ele.element("arrays");
        if(arrarElement==null)
            return null;
        List<Element> elements = arrarElement.elements("array");
        if(elements.size()==0)
            return new ArrayList<>();
        for (Element element : elements){
            String valueType = getAttributeValue(element,"valueType");
            if(valueType==null){
                List<Element> _ele =  element.elements();
                if(_ele.size()>0){
                    valueType = _ele.get(0).getName();
                }else{
                    valueType = "";
                }
            }

            if("dictionary".equals(valueType.toLowerCase())||"dictionaries".equals(valueType.toLowerCase())){
                Map<String,Object> map = parseMap(element,"dictionaries","dictionary","key");
                mapList.add(map);
            }
            else if("array".equals(valueType.toLowerCase())||"arrays".equals(valueType.toLowerCase())){
                mapList.add(array(element));
            }
            else{

                mapList.add(getData(element));
            }

        }
        return mapList;
    }
    public static Map<String,String> parseMapValueString(Element element,String tagNames,String tagName,String key){
        Element pElement = element.element(tagNames);
        if(pElement==null)
            return new LinkedHashMap<>();
        List<Element> elementList = pElement.elements(tagName);
        if(elementList!=null && elementList.size()>0) {
            Map<String,String> map = new LinkedHashMap<>();
            Iterator<Element> iterator = elementList.iterator();
            while (iterator.hasNext()){
                Element elementItem = iterator.next();
                String keyValue = getAttributeValue(elementItem,key);
                String value  = elementItem.getTextTrim();
                map.put(keyValue,value);
            }
            return map;
        }
        return new LinkedHashMap<>();
    }
   public static String getAttributeValue(Element element,String name){
       Attribute attribute =  element.attribute(name);
       if(attribute==null)
           return null;
       return attribute.getValue();
   }

    public static Object getAttributeObject(Element element,String name){
        Attribute attribute =  element.attribute(name);
        if(attribute==null)
            return null;
        return attribute.getData();
    }

    public static boolean getAttributeBool(Element element,String name){
        Attribute attribute =  element.attribute(name);
        if(attribute==null)
            return false;
        if("false".equals(attribute.getData())) return false;
        if("true".equals(attribute.getData())) return true;
        return false;
    }

    public static Integer getAttributeInt32(Element element,String name){
        Attribute attribute =  element.attribute(name);
        if(attribute==null)
            return 0;
        return  Integer.parseInt(attribute.getValue());
    }


    public static Object getData(Element element,String name){
        Element element1 = element.element(name);
        if(element1==null) return null;
        return element1.getData();
    }

    public static String getText(Element element,String name){
        Element element1 = element.element(name);
        if(element1==null) return null;
        return element1.getText();
    }
    public static String getTextTrim(Element element,String name){
        Element element1 = element.element(name);
        if(element1==null) return null;
        return element1.getTextTrim();
    }
    public static String getTextTrim(Element element){
        return element.getTextTrim();
    }
    public static Object getData(Element element){
        return convertDataType(element);
        //return element.getData();
    }


}
