package com.chr.communication.http;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.utils.LogUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.concurrent.FutureCallback;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.nio.client.CloseableHttpAsyncClient;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import org.apache.http.impl.nio.client.HttpAsyncClients;
import org.apache.http.impl.nio.conn.PoolingNHttpClientConnectionManager;
import org.apache.http.impl.nio.reactor.DefaultConnectingIOReactor;
import org.apache.http.impl.nio.reactor.IOReactorConfig;
import org.apache.http.nio.reactor.ConnectingIOReactor;
import org.apache.http.nio.reactor.IOReactorException;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.charset.Charset;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class HttpUtil {
    @Autowired
    RestTemplate restTemplate;

    public <E> ResponseEntity<E> postJson(String url,Map<String,String> header, Object arg){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if(header!=null){
            header.forEach((k,v)->{
                headers.add(k,v);
            });
        }
        String entityStr =  JSON.toJSONString(arg);
        //MultiValueMap<String,String> multiValueMap = new LinkedMultiValueMap<>();
        //multiValueMap.add("username",username);
        HttpEntity reqEntity = new HttpEntity(entityStr, headers);
        String responseStr = restTemplate.postForObject(url, reqEntity, String.class);
        ResponseEntity<E> respoEntity = JSON.parseObject(responseStr,new TypeReference<ResponseEntity<E>>(){});

        return respoEntity;
    }

    public String post(String url,Map<String,String> header, Object arg){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if(header!=null){
            header.forEach((k,v)->{
                headers.add(k,v);
            });
        }
        String entityStr =  JSON.toJSONString(arg);
        //MultiValueMap<String,String> multiValueMap = new LinkedMultiValueMap<>();
        //multiValueMap.add("username",username);
        HttpEntity reqEntity = new HttpEntity(entityStr, headers);
        String responseStr = restTemplate.postForObject(url, reqEntity, String.class);
        return responseStr;
    }

    public String get(String url,Map<String,String> uriVariables){
        String responseStr = restTemplate.getForObject(url,String.class,uriVariables);
        return responseStr;
    }

    public String get(String url){
        String responseStr = restTemplate.getForObject(url,String.class);
        return responseStr;
    }

    public <E> ResponseEntity<E> postJsonStr(String url,Map<String,String> header, Object arg){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if(header!=null){
            header.forEach((k,v)->{
                headers.add(k,v);
            });
        }
        String entityStr =  arg.toString();
        //MultiValueMap<String,String> multiValueMap = new LinkedMultiValueMap<>();
        //multiValueMap.add("username",username);
        HttpEntity reqEntity = new HttpEntity(entityStr, headers);
        String responseStr = restTemplate.postForObject(url, reqEntity, String.class);
        ResponseEntity<E> respoEntity = JSON.parseObject(responseStr,new TypeReference<ResponseEntity<E>>(){});

        return respoEntity;
    }

    public String postStr(String url,Map<String,String> header, Object arg){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if(header!=null){
            header.forEach((k,v)->{
                headers.add(k,v);
            });
        }
        String entityStr =  arg.toString();
        //MultiValueMap<String,String> multiValueMap = new LinkedMultiValueMap<>();
        //multiValueMap.add("username",username);
        HttpEntity reqEntity = new HttpEntity(entityStr, headers);
        String responseStr = restTemplate.postForObject(url, reqEntity, String.class);
        return responseStr;
    }
    //webservices用
    public static String doPost(String url, String json,Map<String,String> headers,int timeout){
        //创建HttpClient
        try (CloseableHttpClient httpclient = HttpClientBuilder.create().build()){
            //CloseableHttpClient httpclient = HttpClientBuilder.create().build();
            if(timeout==0)
                timeout = 18000;//ms
            RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(timeout).setConnectTimeout(timeout).build();

            //post请求
            HttpPost post = new HttpPost(url);
            post.setConfig(requestConfig);
            if(headers!=null){
                headers.forEach((k,v)->{
                    post.addHeader(k,v);
                });
                if(!headers.containsKey("content-type")){
                    post.addHeader("content-type","application/json;charset=UTF-8");
                }
            }else
                headers = new HashMap<>();

            String result = null ;
            try(CloseableHttpResponse res = httpclient.execute(post)) {
                if(StringUtil.isNoneEmpty(json)){
                    //设置发送请求格式
                    StringEntity s = new StringEntity(json==null?null:json,"UTF-8");
                    s.setContentEncoding("UTF-8");
                    if(!headers.containsKey("content-type")){
                        s.setContentType("application/json;charset=UTF-8");//发送json数据需要设置contentType,ws:application/xml;charset=UTF-8
                    }else{
                        s.setContentType(headers.get("content-type"));//发送json数据需要设置contentType,ws:application/xml;charset=UTF-8
                    }
                    post.setEntity(s); //设置编码
                }
                //发送请求
               // HttpResponse res = httpclient.execute(post);
                if(res.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                    result = EntityUtils.toString(res.getEntity(),"UTF-8");// UTF-8
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return result;
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }
    }


    public static String doGet(String url, String json,Map<String,String> headers,int timeout){
        //创建HttpClient
        try (CloseableHttpClient httpclient = HttpClientBuilder.create().build()){
            //CloseableHttpClient httpclient = HttpClientBuilder.create().build();
            if(timeout==0)
                timeout = 18000;//ms
            RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(timeout).setConnectTimeout(timeout).build();

            //post请求
            HttpGet post = new HttpGet(url);
            post.setConfig(requestConfig);
            if(headers!=null){
                headers.forEach((k,v)->{
                    post.addHeader(k,v);
                });
            }
            String result = null ;
            try(CloseableHttpResponse res = httpclient.execute(post)) {
                if(StringUtil.isNoneEmpty(json)){
                    //设置发送请求格式
                    StringEntity s = new StringEntity(json,"UTF-8");
                    s.setContentEncoding("UTF-8");
                    s.setContentType("application/json;charset=UTF-8");//发送json数据需要设置contentType
                }
                //发送请求
                //HttpResponse res = httpclient.execute(post);
                if(res.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                    result = EntityUtils.toString(res.getEntity(),"UTF-8");// UTF-8
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return result;
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }
    }

    public static String doPostAsync(String url, String json,Map<String,String> headers,int timeout,FutureCallback<HttpResponse> callback){
        //创建HttpClient
        CloseableHttpAsyncClient httpclient = AsyncHttpClient.getHttpClient();;
        //post请求
        HttpPost post = new HttpPost(url);
        if(headers!=null){
            headers.forEach((k,v)->{
                post.addHeader(k,v);
            });
        }
        String result = null ;
        try {
            //设置发送请求格式
            StringEntity s = new StringEntity(json==null?null:json,"UTF-8");
            s.setContentEncoding("UTF-8");
            s.setContentType("application/json;charset=UTF-8");//发送json数据需要设置contentType,ws:application/xml;charset=UTF-8

            post.setEntity(s); //设置编码
            //发送请求
            callback = callback==null?new FutureCallback<HttpResponse>() {
                @Override
                public void completed(HttpResponse httpResponse) {
                    String  result = "";
                    if(httpResponse.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                        try {
                            result = EntityUtils.toString(httpResponse.getEntity(),"UTF-8");// UTF-8
                            LogUtils.getInstance(this.getClass()).info("请求完成:"+result);

                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }else
                        LogUtils.getInstance(this.getClass()).info("请求完成:"+httpResponse.getStatusLine().getStatusCode());

                }

                @Override
                public void failed(Exception e) {
                    LogUtils.getInstance(this.getClass()).error(e.getMessage());
                    throw new RuntimeException(e);
                }

                @Override
                public void cancelled() {
                    LogUtils.getInstance(this.getClass()).error("请求取消");
                }
            }:callback;
            httpclient.execute(post,callback);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return result;
    }


    public static void doGetAsync(String url, String json,Map<String,String> headers,int timeout,FutureCallback<HttpResponse> callback){
        //创建HttpClient
        CloseableHttpAsyncClient httpclient = AsyncHttpClient.getHttpClient();;
        //post请求
        HttpGet post = new HttpGet(url);
        if(headers!=null){
            headers.forEach((k,v)->{
                post.addHeader(k,v);
            });
        }
        String result = null ;
        try {
            //设置发送请求格式
            StringEntity s = new StringEntity(json.toString(),"UTF-8");
            s.setContentEncoding("UTF-8");
            s.setContentType("application/json;charset=UTF-8");//发送json数据需要设置contentType
            //发送请求,处理完之后需要处理任务
            callback = callback==null?new FutureCallback<HttpResponse>() {
                @Override
                public void completed(HttpResponse httpResponse) {
                    String  result = "";
                    if(httpResponse.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                        try {
                            result = EntityUtils.toString(httpResponse.getEntity(),"UTF-8");// UTF-8
                            LogUtils.getInstance(this.getClass()).info("请求完成:"+result);

                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }else
                        LogUtils.getInstance(this.getClass()).info("请求完成:"+httpResponse.getStatusLine().getStatusCode());                }

                @Override
                public void failed(Exception e) {
                    LogUtils.getInstance(this.getClass()).error(e.getMessage());
                    throw new RuntimeException(e);
                }

                @Override
                public void cancelled() {
                    LogUtils.getInstance(this.getClass()).error("请求取消");
                }
            }:callback;
            httpclient.execute(post, callback);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public static String doPostSoap(String url, String soap,Map<String,String> headers, int timeout) {
        String SOAPAction="";
        //请求体
        String retStr = "";
        // 创建HttpClientBuilder
        HttpClientBuilder httpClientBuilder = HttpClientBuilder.create();
        // HttpClient
        try( CloseableHttpClient closeableHttpClient = httpClientBuilder.build()) {
            HttpPost httpPost = new HttpPost(url);
            try( CloseableHttpResponse response = closeableHttpClient
                    .execute(httpPost)) {
                httpPost.setHeader("Content-Type", "text/xml;charset=UTF-8");
                httpPost.setHeader("SOAPAction", SOAPAction);
                StringEntity data = new StringEntity(soap,
                        Charset.forName("UTF-8"));
                httpPost.setEntity(data);
                //CloseableHttpResponse response = closeableHttpClient.execute(httpPost);
                org.apache.http.HttpEntity httpEntity = response.getEntity();
                if (httpEntity != null) {
                    // 打印响应内容
                    retStr = EntityUtils.toString(httpEntity, "UTF-8");
                    System.err.println("response:" + retStr);
                }
                // 释放资源
                closeableHttpClient.close();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            return retStr;
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }

    }

    public static String doSoapXml(String url, String xml, Map<String,String> headers, int timeout){
        //创建HttpClient
        try(CloseableHttpClient httpclient = HttpClientBuilder.create().build()) {
            if(timeout==0)
                timeout = 18000;//ms
            RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(timeout).setConnectTimeout(timeout).build();

            //post请求
            HttpPost post = new HttpPost(url);
            post.setConfig(requestConfig);
            if(headers!=null){
                headers.forEach((k,v)->{
                    post.addHeader(k,v);
                });
            }
            post.addHeader("SOAPAction","");
            String result = null ;
            try (CloseableHttpResponse res = httpclient.execute(post)){
                //设置发送请求格式
                StringEntity s = new StringEntity(xml==null?"":xml,"UTF-8");
                s.setContentEncoding("UTF-8");
                s.setContentType("text/xml;charset=UTF-8");//发送json数据需要设置contentType,ws:application/xml;charset=UTF-8

                post.setEntity(s); //设置编码
                //发送请求
                //HttpResponse res = httpclient.execute(post);
                if(res.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                    result = EntityUtils.toString(res.getEntity(),"UTF-8");// UTF-8
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return result;
        }catch (Exception exception){
            throw new RuntimeException(exception);
        }
        //CloseableHttpClient httpclient = HttpClientBuilder.create().build();

    }
    public static String doSoapXmlAsync(String url, String xml, Map<String,String> headers, int timeout,FutureCallback<HttpResponse> callback){
        //创建HttpClient
        CloseableHttpAsyncClient httpclient = AsyncHttpClient.getHttpClient();;
        //post请求
        HttpPost post = new HttpPost(url);
        if(headers!=null){
            headers.forEach((k,v)->{
                post.addHeader(k,v);
            });
        }
        post.addHeader("SOAPAction","");
        String result = null ;
        try {
            //设置发送请求格式
            StringEntity s = new StringEntity(xml==null?"":xml,"UTF-8");
            s.setContentEncoding("UTF-8");
            s.setContentType("text/xml;charset=UTF-8");//发送json数据需要设置contentType,ws:application/xml;charset=UTF-8

            post.setEntity(s); //设置编码
            //发送请求
            callback = callback==null?new FutureCallback<HttpResponse>() {
                @Override
                public void completed(HttpResponse httpResponse) {
                    String  result = "";
                    if(httpResponse.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                        try {
                            result = EntityUtils.toString(httpResponse.getEntity(),"UTF-8");// UTF-8
                            LogUtils.getInstance(this.getClass()).info("请求完成:"+result);

                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }else
                        LogUtils.getInstance(this.getClass()).info("请求完成:"+httpResponse.getStatusLine().getStatusCode());                }

                @Override
                public void failed(Exception e) {
                    LogUtils.getInstance(this.getClass()).error(e.getMessage());
                    throw new RuntimeException(e);
                }

                @Override
                public void cancelled() {
                    LogUtils.getInstance(this.getClass()).error("请求取消");
                }
            }:callback;
            httpclient.execute(post,callback);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    public static String doPost(String url,Map<String,String> headers, Object arg){
        //创建HttpClient
        try( CloseableHttpClient httpclient = HttpClientBuilder.create().build()) {
            //CloseableHttpClient httpclient = HttpClientBuilder.create().build();
            //post请求
            HttpPost post = new HttpPost(url);
            if(headers!=null){
                headers.forEach((k,v)->{
                    post.addHeader(k,v);
                });
                if(!headers.containsKey("content-type")){
                    post.addHeader("content-type","application/json;charset=UTF-8");
                }
            }

            JSONObject responseJSON = null;
            String result = null ;
            try( CloseableHttpResponse res = httpclient.execute(post)) {
                String entityStr =  JSON.toJSONString(arg);
                //设置发送请求格式
                if(StringUtil.isNoneEmpty(entityStr))
                {
                    StringEntity s = new StringEntity(entityStr,"UTF-8");
                    s.setContentEncoding("UTF-8");
                    s.setContentType("application/json;charset=UTF-8");//发送json数据需要设置contentType
                    post.setEntity(s); //设置编码
                }

                //发送请求
                //HttpResponse res = httpclient.execute(post);
                if(res.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                    result = EntityUtils.toString(res.getEntity(),"UTF-8");// UTF-8
                    //response = JSONObject.fromObject(result);
                    //字符串转换成JSON对象
                    //responseJSON =JSONObject.parseObject(result);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return result;
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }

    }

    /*
    public  ResponseEntity<List<ApiAuthority>> getAuthApi(String username){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("INNER_SIGN",INNER_SIGN);
        Map<String,String> multiValueMap = new HashMap<>();
        multiValueMap.put("content",username);
        HttpEntity entity = new HttpEntity(JSON.toJSONString(multiValueMap), headers);
        //org.springframework.http.ResponseEntity<String> result = restTemplate.exchange(Constant.GET_USER_BY_OAUTH_SERVER_API, HttpMethod.POST, entity, String.class);
        //JSONObject data = JSONObject.parseObject(result.getBody()).getJSONObject("data");
        String userStr = restTemplate.postForObject(Constant.GET_USER_BY_OAUTH_SERVER_API, entity, String.class);
        ResponseEntity<List<ApiAuthority>> respoEntity = JSON.parseObject(userStr,new TypeReference<ResponseEntity< List<ApiAuthority>>>(){});
      //  List<ApiAuthority> entitys= JSON.parseObject((String) userStr.getData(),new TypeReference<List<ApiAuthority>>(){});

        return respoEntity;
    }
     */



    //=============================https


    public static String doSoapXmlAsyncToHttps(String url, String xml, Map<String,String> headers, int timeout,FutureCallback<HttpResponse> callback) throws NoSuchAlgorithmException, KeyManagementException {
        //创建HttpClient
        CloseableHttpAsyncClient httpclient = AsyncHttpClient.getHttpClientToHttps();;
        //post请求
        HttpPost post = new HttpPost(url);
        if(headers!=null){
            headers.forEach((k,v)->{
                post.addHeader(k,v);
            });
        }
        post.addHeader("SOAPAction","");
        String result = null ;
        try {
            //设置发送请求格式
            StringEntity s = new StringEntity(xml==null?"":xml,"UTF-8");
            s.setContentEncoding("UTF-8");
            s.setContentType("text/xml;charset=UTF-8");//发送json数据需要设置contentType,ws:application/xml;charset=UTF-8

            post.setEntity(s); //设置编码
            //发送请求
            callback = callback==null?new FutureCallback<HttpResponse>() {
                @Override
                public void completed(HttpResponse httpResponse) {
                    String  result = "";
                    if(httpResponse.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                        try {
                            result = EntityUtils.toString(httpResponse.getEntity(),"UTF-8");// UTF-8
                            LogUtils.getInstance(this.getClass()).info("请求完成:"+result);

                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }else
                        LogUtils.getInstance(this.getClass()).info("请求完成:"+httpResponse.getStatusLine().getStatusCode());                }

                @Override
                public void failed(Exception e) {
                    LogUtils.getInstance(this.getClass()).error(e.getMessage());
                    throw new RuntimeException(e);
                }

                @Override
                public void cancelled() {
                    LogUtils.getInstance(this.getClass()).error("请求取消");
                }
            }:callback;
            httpclient.execute(post,callback);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    public static String doSoapXmlToHttps(String url, String xml, Map<String,String> headers, int timeout) {
        //创建HttpClient
        try( CloseableHttpClient httpclient = SkipHttpsUtil.getHttpClient()) {
            //CloseableHttpClient httpclient = SkipHttpsUtil.getHttpClient();
            if (timeout == 0)
                timeout = 18000;//ms
            RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(timeout).setConnectTimeout(timeout).build();

            //post请求
            HttpPost post = new HttpPost(url);
            post.setConfig(requestConfig);
            if (headers != null) {
                headers.forEach((k, v) -> {
                    post.addHeader(k, v);
                });
            }
            post.addHeader("SOAPAction", "");
            String result = null;
            try(CloseableHttpResponse res = httpclient.execute(post)) {
                //设置发送请求格式
                StringEntity s = new StringEntity(xml == null ? "" : xml, "UTF-8");
                s.setContentEncoding("UTF-8");
                s.setContentType("text/xml;charset=UTF-8");//发送json数据需要设置contentType,ws:application/xml;charset=UTF-8

                post.setEntity(s); //设置编码
                //发送请求
                //HttpResponse res = httpclient.execute(post);
                if (res.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    result = EntityUtils.toString(res.getEntity(), "UTF-8");// UTF-8
                }
                return result;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }

    }

    public static String doPostToHttps(String url, String json,Map<String,String> headers,int timeout){
        //创建HttpClient
        try( CloseableHttpClient httpclient = SkipHttpsUtil.getHttpClient()) {
            //CloseableHttpClient httpclient = SkipHttpsUtil.getHttpClient();
            if(timeout==0)
                timeout = 18000;//ms
            RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(timeout).setConnectTimeout(timeout).build();

            //post请求
            HttpPost post = new HttpPost(url);
            post.setConfig(requestConfig);
            if(headers!=null){
                headers.forEach((k,v)->{
                    post.addHeader(k,v);
                });
            }
            String result = null ;
            try(CloseableHttpResponse res = httpclient.execute(post)) {
                //设置发送请求格式
                StringEntity s = new StringEntity(json==null?null:json,"UTF-8");
                s.setContentEncoding("UTF-8");
                s.setContentType("application/json;charset=UTF-8");//发送json数据需要设置contentType,ws:application/xml;charset=UTF-8

                post.setEntity(s); //设置编码
                //发送请求
                //HttpResponse res = httpclient.execute(post);
                if(res.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                    result = EntityUtils.toString(res.getEntity(),"UTF-8");// UTF-8
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return result;
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }

    }


    public static String doGetToHttps(String url, String json,Map<String,String> headers,int timeout){
        //创建HttpClient
        try( CloseableHttpClient httpclient = SkipHttpsUtil.getHttpClient()){
            //CloseableHttpClient httpclient =SkipHttpsUtil.getHttpClient();
            if(timeout==0)
                timeout = 18000;//ms
            RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(timeout).setConnectTimeout(timeout).build();

            //post请求
            HttpGet post = new HttpGet(url);
            post.setConfig(requestConfig);
            if(headers!=null){
                headers.forEach((k,v)->{
                    post.addHeader(k,v);
                });
            }
            String result = null ;
            try {
                //设置发送请求格式
                StringEntity s = new StringEntity(json.toString(),"UTF-8");
                s.setContentEncoding("UTF-8");
                s.setContentType("application/json;charset=UTF-8");//发送json数据需要设置contentType
                //发送请求
                HttpResponse res = httpclient.execute(post);
                if(res.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                    result = EntityUtils.toString(res.getEntity(),"UTF-8");// UTF-8
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return result;
        }catch (IOException ex){
            throw new RuntimeException(ex);
        }

    }

    public static String doPostAsyncToHttps(String url, String json,Map<String,String> headers,int timeout,FutureCallback<HttpResponse> callback) {
        //创建HttpClient
        CloseableHttpAsyncClient httpclient = null;
        try {
            httpclient = AsyncHttpClient.getHttpClientToHttps();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (KeyManagementException e) {
            throw new RuntimeException(e);
        }
        ;
        //post请求
        HttpPost post = new HttpPost(url);
        if(headers!=null){
            headers.forEach((k,v)->{
                post.addHeader(k,v);
            });
        }
        String result = null ;
        try {
            //设置发送请求格式
            StringEntity s = new StringEntity(json==null?null:json,"UTF-8");
            s.setContentEncoding("UTF-8");
            s.setContentType("application/json;charset=UTF-8");//发送json数据需要设置contentType,ws:application/xml;charset=UTF-8

            post.setEntity(s); //设置编码
            //发送请求
            callback = callback==null?new FutureCallback<HttpResponse>() {
                @Override
                public void completed(HttpResponse httpResponse) {
                    String  result = "";
                    if(httpResponse.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                        try {
                            result = EntityUtils.toString(httpResponse.getEntity(),"UTF-8");// UTF-8
                            LogUtils.getInstance(this.getClass()).info("请求完成:"+result);

                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }else
                        LogUtils.getInstance(this.getClass()).info("请求完成:"+httpResponse.getStatusLine().getStatusCode());

                }

                @Override
                public void failed(Exception e) {
                    LogUtils.getInstance(this.getClass()).error(e.getMessage());
                    throw new RuntimeException(e);
                }

                @Override
                public void cancelled() {
                    LogUtils.getInstance(this.getClass()).error("请求取消");
                }
            }:callback;
            httpclient.execute(post,callback);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return result;
    }


    public static void doGetAsyncToHttps(String url, String json,Map<String,String> headers,int timeout,FutureCallback<HttpResponse> callback){
        //创建HttpClient
        CloseableHttpAsyncClient httpclient = null;
        try {
            httpclient = AsyncHttpClient.getHttpClientToHttps();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (KeyManagementException e) {
            throw new RuntimeException(e);
        }
        ;
        //post请求
        HttpGet post = new HttpGet(url);
        if(headers!=null){
            headers.forEach((k,v)->{
                post.addHeader(k,v);
            });
        }
        String result = null ;
        try {
            //设置发送请求格式
            StringEntity s = new StringEntity(json.toString(),"UTF-8");
            s.setContentEncoding("UTF-8");
            s.setContentType("application/json;charset=UTF-8");//发送json数据需要设置contentType
            //发送请求,处理完之后需要处理任务
            callback = callback==null?new FutureCallback<HttpResponse>() {
                @Override
                public void completed(HttpResponse httpResponse) {
                    String  result = "";
                    if(httpResponse.getStatusLine().getStatusCode() == HttpStatus.SC_OK){
                        try {
                            result = EntityUtils.toString(httpResponse.getEntity(),"UTF-8");// UTF-8
                            LogUtils.getInstance(this.getClass()).info("请求完成:"+result);

                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }else
                        LogUtils.getInstance(this.getClass()).info("请求完成:"+httpResponse.getStatusLine().getStatusCode());                }

                @Override
                public void failed(Exception e) {
                    LogUtils.getInstance(this.getClass()).error(e.getMessage());
                    throw new RuntimeException(e);
                }

                @Override
                public void cancelled() {
                    LogUtils.getInstance(this.getClass()).error("请求取消");
                }
            }:callback;
            httpclient.execute(post, callback);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}

