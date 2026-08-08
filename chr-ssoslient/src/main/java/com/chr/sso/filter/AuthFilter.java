package com.chr.sso.filter;

import com.alibaba.fastjson.JSONObject;
import com.chr.common.*;
import com.chr.common.exception.AuthFailureException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.utils.LogUtils;
import com.chr.common.utils.RsaUtil;
import com.chr.communication.http.HttpUtil;
import com.chr.sso.annotation.Anonymous;
import com.chr.sso.jwt.JwtTokenUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.env.Environment;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.annotation.Annotation;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wanghao
 * @date 2021/6/20 18:08
 * VERSION 1.0
 */
public class AuthFilter implements HandlerInterceptor {

    private static String privateKey ="MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAJM/VGFtMRw1xoGCHB5LaZ+JfNXYhuoUEwLUVoq7Tn01MwtWMqFwd6LmBUyGw5LbNY/oLTvpAsXl1v2iWUSPJKZi2vtTQUvwf7Js1XsgSb4kvSu8xdDqSrTMZ0+a/GC1WcIXOG0o+scJ7o7ZDd7K4GQ5N2N33YrgujSWkxUe8zoPAgMBAAECgYB/aaxVRYvaUjn7tJ8qI6047FpGHL/ZaxdsOlrMXvmy5EbQB312LoCHR6zMJEy1FdQKOyhxD9ZjcdePz1yZM5fMw0z14haxjDV1OOmEf86zNcT2C7EOEmcC3kqcjYB/vv/9UWGiHJgQlexgwTB84q44szO1DVe5pOW3IVzNuWmZ2QJBANxCCq5z0RTMz6oCBsWwSM4ccTl6aGyNMx8r1TsiJrI2hjdqHY0pdfzuIG/oKiuggKAzxhjpaYimTHsAglx0mU0CQQCrJEgDR4CdRVX/8QDKoRnXSK2we2Q2zp1LLPTQiHQ0GcQZjqcoUIqmAjhsBZO+bLbOH2rAi1KIhfkmE9txb1LLAkEAkjPMP0xlZrckySabNDH1wcqjZZHZKuT3ICPKYHwkz3rd0H7Bqufwh7nREjc7dsYNW0nCntqg0LICZktKPPCwqQJBAIWodTFSc2jgULTtlK+rt9HBqhytkWuYW5Htj1kZaJ+UC+nl1jiPBml2THhYtrU+lFpQgP/VD2UeNKH/Wh+yUJcCQH6sMp0BqYAdjUmFzXciXRsMtsi912Con05QZnpfIDE1PycbemZHAzVlS/6FwDJjDjl6b6oT4sGTHCisLF+R8Zc=";
    private static String publicKey= "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCTP1RhbTEcNcaBghweS2mfiXzV2IbqFBMC1FaKu059NTMLVjKhcHei5gVMhsOS2zWP6C076QLF5db9ollEjySmYtr7U0FL8H+ybNV7IEm+JL0rvMXQ6kq0zGdPmvxgtVnCFzhtKPrHCe6O2Q3eyuBkOTdjd92K4Lo0lpMVHvM6DwIDAQAB";
    @Autowired
    private RsaUtil rsaUtil;
    private List<String> antMatchers = null;
    AntPathMatcher antPathMatcher = new AntPathMatcher();

    private String esbUrl = "/esb/api/result";

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private HttpUtil httpUtil;

    @Autowired
    private Environment evn;
    @Value("${sso.url}")
    private String authUrlPath;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //设置语言环境
        final String lang = request.getHeader("my-accept-lang");
        String requestTokenHeader = request.getHeader("Authorization");
        //若注入头中没有指定的认证头，则读取cookie中的
        if(!StringUtil.isNoneEmpty(requestTokenHeader)){
            requestTokenHeader = getCookie("X-Token",request);
        }
        String username = null;
        String jwtToken = null;
        if(StringUtil.isNoneEmpty(lang)){
            CurrentLanguageHolder.setCurrentLanguage(lang);
        }
        /**
         * 判断是否使用匿名注解
         */
        if(handler instanceof HandlerMethod){
            final Anonymous annotation = findAnnotation((HandlerMethod) handler, Anonymous.class);
            if(annotation!=null){
                if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
                    try {
                        jwtToken = requestTokenHeader.substring(7);
                        username =jwtTokenUtil.getUsernameFromToken(jwtToken);
                        if(!Constant.SUPER_ADMIN_ACCOUNT.equals(username)){
                            String mUrl = "";
                            if(authUrlPath.endsWith("/")){
                                mUrl =authUrlPath+"getUser";
                            }else
                                mUrl=authUrlPath+"/getUser";
                            ResponseEntity re =  httpUtil.postJson(mUrl,null,Request.create(username));
                            if(re.getCode()==200){
                                Object data = re.getData();
                                ObjectMapper objectMapper = new ObjectMapper();
                                try {
                                    String userData = rsaUtil.Decrypt(data.toString(),privateKey);
                                    Map<String,Object> map = objectMapper.readValue(userData,Map.class);
                                    if(map.containsKey("userName"))
                                        CurrentUserHolder.setUser(map.get("userName"));
                                    CurrentUserInfoHolder.setUserInfo(map);
                                }catch (Exception e){
                                    CurrentUserHolder.setUser(data);
                                    CurrentUserInfoHolder.setUserInfo(data);
                                }
                            }
                        }else
                        {
                            CurrentUserHolder.setUser(username);
                        }

                    }catch (Exception exception){
                        LogUtils.getInstance(this.getClass()).error(exception.getMessage());
                    }
                }
                return true;
            }
        }

        //校验token是否过期
        if(antMatchers==null)bindNoneUriProp();
        //判断当前是否是登录URL
        String url = request.getServletPath();
        for(String r : antMatchers){
            if(antPathMatcher.match(r, url)){
                //放掉总线，总线无用户
                 if(url.startsWith(esbUrl))
                     return true;
                if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
                    jwtToken = requestTokenHeader.substring(7);
                    try {
                        username =jwtTokenUtil.getUsernameFromToken(jwtToken);
                    }catch (Exception ex){
                        return true;
                    }
                    if(!Constant.SUPER_ADMIN_ACCOUNT.equals(username)){
                        String mUrl = "";
                        if(authUrlPath.endsWith("/")){
                            mUrl =authUrlPath+"getUser";
                        }else
                            mUrl=authUrlPath+"/getUser";
                        ResponseEntity re =  httpUtil.postJson(mUrl,null,Request.create(username));
                        if(re.getCode()==200){
                            Object data = re.getData();
                            ObjectMapper objectMapper = new ObjectMapper();
                            try {
                                String userData = rsaUtil.Decrypt(data.toString(),privateKey);
                                Map<String,Object> map = objectMapper.readValue(userData,Map.class);
                                if(map.containsKey("userName"))
                                    CurrentUserHolder.setUser(map.get("userName"));
                                CurrentUserInfoHolder.setUserInfo(map);
                            }catch (Exception e){
                                CurrentUserHolder.setUser(data);
                                CurrentUserInfoHolder.setUserInfo(data);
                            }
                        }
                        CurrentUserHolder.setUser(username);
                    }else
                    {
                        CurrentUserHolder.setUser(username);
                    }
                }
                return true;
            }
        }
        //判断当前是否是登录URL

        // JWT报文表头的格式是"Bearer token". 去除"Bearer ",直接获取token
        // only the Token
        if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
            jwtToken = requestTokenHeader.substring(7);
        } else {
            failure(response,ErrorCode.AUTH_FAILED.code(), ErrorCode.AUTH_FAILED.message());
            return false;
        }
        if(!StringUtils.hasText(jwtToken))
        {
            failure(response,ErrorCode.AUTH_FAILED.code(), ErrorCode.AUTH_FAILED.message());
            return false;
        }
        Map<String,String> head = new HashMap<>();
        head.put("Authorization",requestTokenHeader);
        Request<String> args = new Request();
        args.setData(url);
        try{
            String _url;
            if(authUrlPath.endsWith("/")){
                _url =authUrlPath+"validatePathAndToken";
            }else
                _url=authUrlPath+"/validatePathAndToken";
            ResponseEntity re =  httpUtil.postJson(_url,head,args);
            if(re.getCode()==200){
                Object data = re.getData();
                if(data instanceof String){
                    ObjectMapper objectMapper = new ObjectMapper();
                    try {
                        String userData = rsaUtil.Decrypt(data.toString(),privateKey);
                        Map<String,Object> map = objectMapper.readValue(userData,Map.class);
                        if(map.containsKey("userName"))
                            CurrentUserHolder.setUser(map.get("userName"));
                        CurrentUserInfoHolder.setUserInfo(map);
                    }catch (Exception e){
                        CurrentUserHolder.setUser(data);
                        CurrentUserInfoHolder.setUserInfo(data);
                    }
                }
               // CurrentUserHolder.setUser(re.getData());
                return true;
            }else {
                failure(response,re.getCode(),re.getData().toString());
                return false;
            }

        }catch (Exception ex){
            failure(response,ErrorCode.AUTH_FAILED.code(),ex.getMessage());
            return false;
        }
        //获取到url，通过功能查看用户是否有权限
        //有权限方形，否则退出
    }
    public void failure(HttpServletResponse response,int code,String msg) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", code);
        jsonObject.put("data",msg);
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type,Content-Length, Authorization, Accept,X-Requested-With");
        response.setHeader("Access-Control-Allow-Methods", "PUT,POST,GET,DELETE,OPTIONS");


        try {
            response.getWriter().write(jsonObject.toJSONString());
        } catch (IOException e) {
            throw new AuthFailureException("JWT Token has expired",e);
        }
    }
    private List<String> bindNoneUriProp() {
        Binder binder = Binder.get(evn);
        return antMatchers = binder.bind("sso.antmatchers", Bindable.listOf(String.class)).get();
    }

    protected <T extends Annotation> T findAnnotation(final HandlerMethod handlerMethod,
                                                      final Class<T> annotationType) {
        // 搜索方法级别注解
        final T annotation = handlerMethod.getMethodAnnotation(annotationType);
        if (annotation != null) {
            return annotation;
        }
        // 搜索类级别注解
        return AnnotationUtils.findAnnotation(handlerMethod.getBeanType(), annotationType);
    }
    public String convertObjectToJson(Object object) throws JsonProcessingException {
        if (object == null) {
            return null;
        }
        ObjectMapper mapper = new ObjectMapper();
        return mapper.writeValueAsString(object);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        CurrentUserHolder.removeCurrentUser();
        CurrentLanguageHolder.removeCurrentLanguage();
        CurrentUserInfoHolder.removeCurrentUserInfo();
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }


    public String getCookie(String key, HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (key.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

}
