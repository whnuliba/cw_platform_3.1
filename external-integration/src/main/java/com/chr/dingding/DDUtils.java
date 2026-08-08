/*
package com.chr.dingding;

import com.aliyun.dingtalkcontact_1_0.models.GetUserResponse;
import com.aliyun.tea.TeaException;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiV2UserGetRequest;
import com.dingtalk.api.request.OapiV2UserGetuserinfoRequest;
import com.dingtalk.api.response.OapiV2UserGetResponse;
import com.dingtalk.api.response.OapiV2UserGetuserinfoResponse;
import com.taobao.api.ApiException;

import java.util.HashMap;
import java.util.Map;

*/
/**
 * DDService
 * 2022/12/16 11:08
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * intell-plant
 *//*

public class DDUtils {
    public static Result< Map<String,String>> getUserInfo(String code){
        // 获取access_token，注意正式代码要有异常流处理
        try {
            String access_token= AccessTokenUtil.getToken();
            DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/v2/user/getuserinfo");
            OapiV2UserGetuserinfoRequest request = new OapiV2UserGetuserinfoRequest();
            request.setCode(code);
            OapiV2UserGetuserinfoResponse response = client.execute(request, access_token);
            // 查询得到当前用户的userId
            // 获得到userId之后应用应该处理应用自身的登录会话管理（session）,避免后续的业务交互（前端到应用服务端）每次都要重新获取用户身份，提升用户体验
            String userId = response.getResult().getUserid();
            Map<String,String> map = new HashMap<>();
            map.put("access_token",access_token);
            map.put("userId",userId);
            return Result.ok(map);
        } catch (Exception e) {
            throw new BussinessException("获取用户ID失败"+e);
        }

    }
    public static Result<DDUserInfo> getCorUserInfo(String userId,String access_token){
        DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/v2/user/get");
        OapiV2UserGetRequest req = new OapiV2UserGetRequest();
        req.setUserid(userId);
        try {
            OapiV2UserGetResponse rsp = client.execute(req, access_token);
            OapiV2UserGetResponse.UserGetResponse response =  rsp.getResult();
            DDUserInfo ddUserInfo = new DDUserInfo();
            ddUserInfo.setUserId(userId);
            ddUserInfo.setRealName(response.getName());
            ddUserInfo.setMobile(response.getMobile());
            ddUserInfo.setLoginId(response.getLoginId());
            ddUserInfo.setEmail(response.getEmail());
            return Result.ok(ddUserInfo);
        } catch (ApiException e) {
            throw new RuntimeException(e);
        }
    }
    */
/**
     * 使用 Token 初始化账号Client
     * @return Client
     * @throws Exception
     *//*

    public static com.aliyun.dingtalkcontact_1_0.Client createClient() throws Exception {
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config();
        config.protocol = "https";
        config.regionId = "central";
        return new com.aliyun.dingtalkcontact_1_0.Client(config);
    }
    public static GetUserResponse getUserSelfInfo(String unionId,String accessToken) throws Exception {
        com.aliyun.dingtalkcontact_1_0.Client client = DDUtils.createClient();
        com.aliyun.dingtalkcontact_1_0.models.GetUserHeaders getUserHeaders = new com.aliyun.dingtalkcontact_1_0.models.GetUserHeaders();
        getUserHeaders.xAcsDingtalkAccessToken =accessToken;
        try {
            return client.getUserWithOptions(unionId, getUserHeaders, new com.aliyun.teautil.models.RuntimeOptions());
        } catch (TeaException err) {
            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
            }
            throw err;
        } catch (Exception _err) {
            TeaException err = new TeaException(_err.getMessage(), _err);
            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
            }
          throw _err;
        }
    }
}
*/
