package com.chr.external.common;

import com.alibaba.fastjson.JSON;
import com.chr.cache.RedisClientService;
import com.chr.common.Assert;
import com.chr.common.Constant;
import com.chr.common.exception.BussinessException;
import com.chr.communication.http.HttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;

/**
 * IAMUtils
 * 2023/3/16 14:58
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * intell-plant
 */
@Component
public class IAMUtils {
    @Autowired
    private HttpUtil httpUtil;
    @Autowired
    private RedisClientService redisClientService;
    private static final String IAM_SSO = "IAM";
    private static final String RETRY_URL_KEY = "RETRY_URL";
    private static final String ACCESS_TOKE_KEY = "TOKEN_URL";
    private static final String USER_INFO_KEY = "USER_URL";

    private static final String AUTH_URL_KEY = "AUTH_URL";

    private static final String AUTH_LOGOUT_URL_KEY = "LOGOUT_URL";
    private static final String APP_ID = "APP_ID";
    private static final String SECRET = "SECRET";

    private static final String TIME_OUT = "TIME_OUT";

    private static final String AES_ECB_KEY = "AES_ECB_IV";
    private static final String AES_ECB_DEFAULT="791d75c47e409280";
    private static final String AUTHORIZATION_CODE = "authorization_code";

    private static final String API_SECRET_KEY = "API_SECRET";
    public IAMResult getUserId(String accessToken){
        Object userUrlObj = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,USER_INFO_KEY);
        Assert.notEmpty(userUrlObj,"没有配置用户地址");
        String url  = userUrlObj.toString();
        String full_url = MessageFormat.format("{0}?access_token={1}",url,accessToken);
        String resp = HttpUtil.doGet(full_url,null,null,18000);
        IAMResult result = JSON.parseObject(resp,IAMResult.class);
        if(result==null)
            throw new BussinessException("01|IAM在获取用户没有返回");
        return result;
    }
    public IAMResult getAccessToken(String code){
        Object secretObj = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,SECRET);
        Assert.notEmpty(secretObj,"secretObj");
        Object appIdObj = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,APP_ID);
        Assert.notEmpty(appIdObj,"没有配置client_id");
        Object oUrl = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,ACCESS_TOKE_KEY);
        Assert.notEmpty(oUrl,"没有配置URL");
        String grant_type = AUTHORIZATION_CODE;
        String client_id = appIdObj.toString();
        String client_secret = secretObj.toString();
        String url  = oUrl.toString();
        String full_url = MessageFormat.format("{0}?client_id={1}&client_secret={2}&grant_type={3}&code={4}",url,client_id,client_secret,grant_type,code);
        String resp = HttpUtil.doGet(full_url,null,null,18000);
        IAMResult result = JSON.parseObject(resp,IAMResult.class);
        if(result==null)
            throw new BussinessException("01|IAM在获取AccessToken没有返回");
        return result;
    }

    public IAMResult retryIam(){
        Object userUrlObj = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,RETRY_URL_KEY);
        Assert.notEmpty(userUrlObj,"没有配置IAM存活校验地址");
        String url  = userUrlObj.toString();
        IAMResult result = null;
        try {
            String resp = HttpUtil.doGet(url,null,null,18000);
             result = JSON.parseObject(resp,IAMResult.class);
            if(result==null)
            {
                result = new IAMResult();
                result.setError(300);
            }

        }catch (Exception ex){
            result = new IAMResult();
            result.setError(300);
        }
        return result;
    }

    public IAMResult initIamMeta(){
        IAMResult result = new IAMResult();
        Object appIdObj = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,APP_ID);
        Assert.notEmpty(appIdObj,"没有配置client_id");
        Object oUrl = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,AUTH_URL_KEY);
        Assert.notEmpty(oUrl,"没有配置IAM的URL");
        Object logUrl = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,AUTH_LOGOUT_URL_KEY);
        result.setAppId(appIdObj.toString());
        result.setAuthUrl(oUrl.toString());
        result.setLogOutUrl(logUrl==null?null:logUrl.toString());
        return result;
    }

    public String getEcbKey(){
        Object strObj = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,AES_ECB_KEY);
        if(strObj==null)
            return AES_ECB_DEFAULT;
        return strObj.toString();
    }

    public String getApiSecretKey(){
        Object strObj = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,API_SECRET_KEY);
        if(strObj==null)
            return null;
        return strObj.toString();
    }

    public IAMRequestDto getAppInfo(){
        Object secretObj = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,SECRET);
        Assert.notEmpty(secretObj,"secretObj");
        Object appIdObj = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,APP_ID);
        Assert.notEmpty(appIdObj,"没有配置client_id");
        IAMRequestDto iamRequestDto = new IAMRequestDto();
        Object apiSecretObj = redisClientService.hashGet( Constant.SYS_PARAMS_PREFIX_V2+IAM_SSO,API_SECRET_KEY);
        if(apiSecretObj==null)
        {
            iamRequestDto.setApiSecret(null);
        }else {
            iamRequestDto.setApiSecret(apiSecretObj.toString());
        }

        iamRequestDto.setAPP_ID(appIdObj.toString());
        iamRequestDto.setSECRET(secretObj.toString());
        return iamRequestDto;
    }
}
