/*
package com.chr.dingding;

import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiGettokenRequest;
import com.dingtalk.api.response.OapiGettokenResponse;
import com.taobao.api.ApiException;

*/
/**
 * AccessTokenUtil
 * 2022/12/16 12:43
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * intell-plant
 *//*

public class AccessTokenUtil {
    public static String getToken() throws ApiException {
        DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/gettoken");
        OapiGettokenRequest request = new OapiGettokenRequest();
        request.setAppkey("ding6khshvg7hl66rwbj");
        request.setAppsecret("jaJwUCCUag8CsnY_jC_Et9krp8qzJ5QPXZ7lychrY7HuZCu70L_0ui1FRZy_m7Or");
        request.setHttpMethod("GET");
        OapiGettokenResponse response = client.execute(request);
       // System.out.println(response.getBody())
        return  response.getAccessToken();
    }
}
*/
