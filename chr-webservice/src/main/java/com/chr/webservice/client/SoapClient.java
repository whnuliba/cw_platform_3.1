package com.chr.webservice.client;

import com.alibaba.fastjson.JSON;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.endpoint.ClientImpl;
import org.apache.cxf.endpoint.Endpoint;
import org.apache.cxf.jaxws.endpoint.dynamic.JaxWsDynamicClientFactory;
import org.apache.cxf.service.model.*;

import javax.xml.namespace.QName;
import java.time.LocalDateTime;
import java.util.*;

/**
 * ClassName PullSoapInfo
 * Description
 * Create by 王浩
 * Date 2021/9/16 20:00
 */
public class SoapClient {
    public static List<WebserviceInfo>  pullSoapInfo(WebserviceInfo ws){
        Client client =getClient(ws);
        ClientImpl clientImpl = (ClientImpl) client;
        Endpoint endpoint = clientImpl.getEndpoint();
        List<ServiceInfo> serviceInfos = endpoint.getService().getServiceInfos();
        List<WebserviceInfo> wss = new ArrayList<WebserviceInfo>();
        for( ServiceInfo serviceInfo : serviceInfos){
            serviceInfo.getTargetNamespace();
            QName qName=serviceInfo.getName();
            if(qName!=null){
                ws.setTargetNamespace(qName.getNamespaceURI());
                ws.setServerName(qName.getLocalPart());
            }
            Collection<BindingInfo> bds = serviceInfo.getBindings();
            for(BindingInfo bd :bds){
                Collection<BindingOperationInfo> bois =bd.getOperations();
                for(BindingOperationInfo boi :bois){
                    List<WebserviceParams> wps = new ArrayList<WebserviceParams>();
                    //获取方法名
                    String uuid = UUID.randomUUID().toString();
                    WebserviceInfo _ws = new WebserviceInfo();
                    _ws.setServerName(ws.getServerName());
                    _ws.setTargetNamespace(ws.getTargetNamespace());
                    _ws.setWsdl(ws.getWsdl());
                    _ws.setCreateTime(LocalDateTime.now());
                    String mName = boi.getOperationInfo().getInputName();
                    if(mName==null)
                        mName =boi.getOperationInfo().getName().getLocalPart();
                    _ws.setMethodName(mName);
                    BindingMessageInfo inputMessageInfo = null;
                    if (!boi.isUnwrapped()) {
                        //OrderProcess uses document literal wrapped style.
                        inputMessageInfo = boi.getWrappedOperation().getInput();
                    } else {
                        inputMessageInfo = boi.getUnwrappedOperation().getInput();
                    }
                    List<MessagePartInfo> parts = inputMessageInfo.getMessageParts();
                    //获取参数

                    for(MessagePartInfo part : parts){
                        WebserviceParams wp = new WebserviceParams();
                        wp.setParamName(part.getElementQName().getLocalPart());
                        wps.add(wp);
                        //Class<?> partClass = part.getTypeClass();
                    }
                    _ws.setParams(wps);
                    wss.add(_ws);
                }
            }
        }
        return wss;
    }
    public static Object invoke(WebserviceInfo ws,Object ...args){
        Client client = getClient(ws);
        ClientImpl clientImpl = (ClientImpl)client;
        Endpoint endpoint = clientImpl.getEndpoint();
        // Make use of CXF service model to introspect the existing WSDL
        ServiceInfo serviceInfo = endpoint.getService().getServiceInfos().get(0);
        // 创建QName来指定NameSpace和要调用的service
        String localPart=ws.getServerName()+"SoapBinding";
        QName bindingName = new QName(ws.getTargetNamespace(), localPart);
        BindingInfo binding = serviceInfo.getBinding(bindingName);
         if(binding==null && serviceInfo.getBindings().size()>0)
         {
             Optional<BindingInfo> bd =  serviceInfo.getBindings().stream().findFirst();
             if(bd.isPresent()){
                 binding = bd.get();
             }
         }
        //创建QName来指定NameSpace和要调用的方法绑定方法
        QName opName = new QName(ws.getTargetNamespace(), ws.getMethodName());//selectOrderInfo

        BindingOperationInfo boi = binding.getOperation(opName);
        BindingMessageInfo inputMessageInfo = null;
        if (!boi.isUnwrapped()) {
            inputMessageInfo = boi.getWrappedOperation().getInput();
        } else {
            inputMessageInfo = boi.getUnwrappedOperation().getInput();
        }

        List<MessagePartInfo> parts = inputMessageInfo.getMessageParts();

        /***********************以下是初始化参数，组装参数；处理返回结果的过程******************************************/
        Object[] parameters = new Object[parts.size()];
        if(parts.size()==args.length){
            for(int m=0;m<parts.size();m++){
                MessagePartInfo  part=parts.get(m);
                // 取得对象实例
                Class<?> partClass = part.getTypeClass();//OrderInfo.class;
                //Object o =partClass.newInstance();
                //实例化对象
                Object initDomain=null;
                //普通参数的形参，不需要fastJson转换直接赋值即可
                if("java.lang.String".equalsIgnoreCase(partClass.getCanonicalName())){
                    initDomain=args[m].toString();
                }
                else if("int".equalsIgnoreCase(partClass.getCanonicalName())){
                    initDomain=args[m];
                }
                //如果是数组
                else if(partClass.getCanonicalName().indexOf("[]")>-1){
                    //转换数组
                    initDomain= JSON.parseArray(args[m].toString(),partClass.getComponentType());
                }else{
                    initDomain= JSON.parseObject(args[m].toString(),partClass);
                }
                parameters[m]=initDomain;
            }
        }
        //定义返回结果集
        Object[] result=null;
        //普通参数情况 || 对象参数情况  1个参数 ||ArryList集合
        try {
            result = client.invoke(opName,parameters);
        }catch (Exception ex){
            ex.printStackTrace();
        }
        //返回调用结果
        if(result.length>0){

            return  JSON.toJSON(result[0]).toString();
        }
        return null;
    }
    public static Client getClient(WebserviceInfo ws){
        String wsdl = ws.getWsdl();
        JaxWsDynamicClientFactory factory = JaxWsDynamicClientFactory.newInstance();
        QName servername = new QName(ws.getTargetNamespace(), ws.getServerName());
        Client client =null;
        if(ws.getTargetNamespace()==null || ws.getServerName()==null || ws.getServerName().isEmpty())
            client= factory.createClient(wsdl);
        else
            client=factory.createClient(wsdl,servername);

        return client;
    }
}
