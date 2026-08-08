package com.chr.external.controller;

import com.chr.common.*;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.external.common.CookieUtils;
import com.chr.external.common.IAMResult;
import com.chr.external.common.IAMUtils;
import com.chr.security.handler.MyUserDetailsService;
import com.chr.security.jwt.JwtResponse;
import com.chr.security.jwt.JwtTokenUtil;
import com.chr.security.jwt.JwtUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * IAMController
 * 2023/3/16 14:50
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * intell-plant
 */
@RestController
@RequestMapping("iam")
public class IAMController {
    private final static String IAM_ACCESS_TOKEN = "iam_access_token";
    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private MyUserDetailsService userDetailsService;
    @Autowired
    private IAMUtils iamUtils;

    @PostMapping("iam-logout")
    public ResponseEntity logout(HttpServletRequest request, HttpServletResponse response){
        CookieUtils.removeCookie(IAM_ACCESS_TOKEN,request,response);
        return ResponseEntity.success(iamUtils.initIamMeta());
    }
    @PostMapping("iam-init")
    public ResponseEntity initIamMeta(){
        return ResponseEntity.success(iamUtils.initIamMeta());
    }
    @PostMapping("iam-accessToken")
    public ResponseEntity getAccessToken(@RequestBody Request<String> data,HttpServletRequest request, HttpServletResponse response){
        if(!Request.isRequest(data))
            return ResponseEntity.error("传入的参数不能空");
        IAMResult result = iamUtils.getAccessToken(data.getData());
        if(result.getError()==100016){
            CookieUtils.removeCookie(IAM_ACCESS_TOKEN,request,response);
            return ResponseEntity.error(405,result.getError_description()+"|accessToken已经过期");
        }
        String accessToken = result.getAccess_token();
        if(!StringUtil.isNoneEmpty(accessToken))
            return ResponseEntity.error(ErrorCode.AUTH_FAILED);
        //写入cookie
        CookieUtils.addCookie(IAM_ACCESS_TOKEN,accessToken,response);
        return ResponseEntity.success(setResponseUser(accessToken));
    }

    /**
     * 检查用户是有已经登录，查看当前是否有iam_access_token
     * @return
     */
    @PostMapping("iam-userinfo")
    public ResponseEntity iamLogin1(HttpServletRequest request){
        String iam_access_token = CookieUtils.getCookie(IAM_ACCESS_TOKEN,request);
        if(StringUtil.isNoneEmpty(iam_access_token)){
            return ResponseEntity.success(setResponseUser(iam_access_token));
        }
        return ResponseEntity.error(ErrorCode.AUTH_FAILED);
    }
     /**
     * sso存活检测 ,3000钟重试，还是失败 启用本地登录，300时 直接启用本地登录
     * @return
     */
    @PostMapping("iam-lived")
    public ResponseEntity iamLogin() throws InterruptedException {
        IAMResult result = iamUtils.retryIam();
        if(result.getError()!=100001)
        {
            Thread.sleep(3000);
            result = iamUtils.retryIam();
        }
        if(result.getError()!=100001)
            return ResponseEntity.error(300,ErrorCode.AUTH_FAILED);
        return ResponseEntity.success();
    }

    private JwtResponse setResponseUser(String iam_access_token){
        IAMResult result = iamUtils.getUserId(iam_access_token);
        if(result.getError()==100016)
            throw new BussinessException(ErrorCode.AUTH_FAILED.code(),result.getError_description());
        Assert.notEmpty(result.getUid(),"IAM通过accessToken获取用户失败。值为空");

        final UserDetails userDetails = userDetailsService
                .loadUserByUsername(result.getUid());
        final String token = jwtTokenUtil.generateToken(result.getUid());
        return new JwtResponse(token,(JwtUser) userDetails);
    }

}
