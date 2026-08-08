package com.chr.external.service;

import com.chr.common.StringUtil;
import com.chr.common.result.Page;
import com.chr.external.common.*;
import com.chr.security.module.entity.RoleInfo;
import com.chr.security.module.entity.UserInfo;
import com.chr.security.module.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * IAMRoleService
 * 2023/3/21 13:47
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Service
public class IAMRoleService {
    @Autowired
    private IAMUtils iamUtils;

    @Autowired
    private UserInfoService userInfoService;

    public IAMUserRoleDto pullUserRole(RequestDto<PageDto> infoDto){
        IAMUserRoleDto<List<IAMUserRoleDto.PageData>> response = new IAMUserRoleDto<>();
        IAMUserRoleDto.PageResult<List<IAMUserRoleDto.PageData>> innerResult = new IAMUserRoleDto.PageResult<>();
        response.setResult(innerResult);
        response.setCode(0);
        response.setMsg("成功");
        response.setEsRequestid(infoDto.getRequestid());
        if(infoDto==null)
        {
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("页参数为空，或不正确");
            return response;
        }

        List<RequestDto.IAMData<PageDto>>  resultData  = infoDto.getDatas();
        if(resultData ==null || resultData.size()==0){
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("页参数为空，或不正确");
            return response;
        }
        PageDto pageDto = resultData.get(0).getDATA();
        if(pageDto==null )
        {
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("页参数为空，或不正确");
            return response;
        }
        try {
            IAMRequestDto iamRequestDto = iamUtils.getAppInfo();
            IAMRequestDto request = resultData.get(0).getREQUEST();
            String appId = request.getAPP_ID();
            String secret = request.getSECRET();
            try {
                secret=IAMAESUtils.decrypt(secret,iamUtils.getEcbKey());
            } catch (Exception e) {
                innerResult.setCode("INVALID_APP");
                innerResult.setMsg("AES密码解密失败"+e.getMessage());
                return response;
            }
            if(!StringUtil.isNoneEmpty(appId) || !StringUtil.isNoneEmpty(secret))
            {
                innerResult.setCode("INVALID_REQUEST_ID");
                innerResult.setMsg("APP请求不合法");
                return response;
            }
            if(!StringUtil.isNoneEmpty(iamRequestDto.getAPP_ID()) || !StringUtil.isNoneEmpty(iamRequestDto.getApiSecret()))
            {
                innerResult.setCode("INVALID_APP");
                innerResult.setMsg("系统未配置APP和SECRET参数");
                return response;
            }
            if(!StringUtil.isNoneEmpty(iamRequestDto.getApiSecret())){
                innerResult.setCode("INVALID_APP");
                innerResult.setMsg("EAM未配置API-SECRET明文");
                return response;
            }
            if(!iamRequestDto.getAPP_ID().trim().equals(appId.trim()) ||  !iamRequestDto.getApiSecret().trim().equals(secret.trim())){
                innerResult.setCode("INVALID_REQUEST_ID");
                innerResult.setMsg("调用的appId["+iamRequestDto.getAPP_ID()+"|"+appId+"]或secret和本系统登记的不一致源"+secret +"注册"+iamRequestDto.getApiSecret());
                return response;
            }

            Page<UserInfo> page = new Page<>();
            page.setCurrent(pageDto.getPAGE_NUM());
            page.setPageSize(pageDto.getPAGE_SIZE());
            Page<UserInfo> userInfoPage = userInfoService.getAllPages(page);
            List<IAMUserRoleDto.PageData> pageDataList = new ArrayList<>();
            innerResult.setDatas(pageDataList);
            innerResult.setTotalpagesize(userInfoPage.getTotal());
            innerResult.setHasmore(true);
            innerResult.setCode("SUCCESS");
            innerResult.setMsg("成功");
            Integer pageCount =pageDto.getPAGE_NUM()*pageDto.getPAGE_SIZE()+pageDto.getPAGE_SIZE();
            Integer total = userInfoPage.getTotal();
            if(total<=pageCount){
                innerResult.setHasmore(false);
            }
            userInfoPage.getData().forEach(c->{
                List<RoleInfo> roleInfoList = c.getRoles();
                IAMUserRoleDto.PageData pageData = new IAMUserRoleDto.PageData();
                pageData.setACCOUNT_ID(c.getUserName());
                if(roleInfoList !=null && roleInfoList.size()>0){
                    List<IAMUserRoleDto.IAMRoleData> iamRoleData = roleInfoList.stream().map(d->{
                        IAMUserRoleDto.IAMRoleData iamRoleData1 = new IAMUserRoleDto.IAMRoleData();
                        iamRoleData1.setPERM_TYPE(d.getRoleType()!=null && d.getRoleType()==1?"群组":"角色");
                        iamRoleData1.setPERM_ID(d.getRoleCode());
                        iamRoleData1.setPERM_NAME(d.getRoleName());
                        return iamRoleData1;
                    }).collect(Collectors.toList());
                    pageData.setPERM_LIST(iamRoleData);
                    pageDataList.add(pageData);
                }
            });
            return response;
        }catch (Exception ex){
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("数据获取失败"+ex.getMessage());
            return response;
        }
    }
}
