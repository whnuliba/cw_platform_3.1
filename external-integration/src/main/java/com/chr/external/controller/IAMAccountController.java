package com.chr.external.controller;
import com.chr.common.CurrentUserHolder;
import com.chr.external.common.IAMResponse;
import com.chr.external.common.IAMUserInfoDto;
import com.chr.external.common.IAMUserPwdDto;
import com.chr.external.common.RequestDto;
import com.chr.external.service.IAMUserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * IAMOperController
 * 2023/3/21 10:24
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@RestController
@RequestMapping("iam/account")
public class IAMAccountController {
    @Autowired
    private IAMUserInfoService iamUserInfoService;
    @PostMapping("update")
    public IAMResponse<String> createOrUpdateUser(@RequestBody IAMUserInfoDto infoDto){
        CurrentUserHolder.setUser("IAM");
        return iamUserInfoService.createOrUpdateUser(infoDto);
    }
    @PostMapping("resetPwd")
    public IAMResponse<String> changeUserPwd(@RequestBody RequestDto<IAMUserPwdDto> infoDto){
        CurrentUserHolder.setUser("IAM");
        return iamUserInfoService.changeUserPwd(infoDto);
    }
}
