package com.chr.external.controller;

import com.chr.common.CurrentUserHolder;
import com.chr.external.common.*;
import com.chr.external.service.IAMOrganizationService;
import com.chr.external.service.IAMRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * IAMOrganizationController
 * 2023/3/21 13:40
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@RestController
@RequestMapping("iam")
public class IAMOrganizationController {
    @Autowired
    private IAMOrganizationService iamOrganizationService;
    @Autowired
    private IAMRoleService iamRoleService;
    @PostMapping("org/createOrUpdate")
    public IAMResponse createOrUpdate(@RequestBody RequestDto<IAMOrgDto> infoDto){
        CurrentUserHolder.setUser("IAM");
      return iamOrganizationService.createOrUpdate(infoDto);
    }

    @PostMapping("role/user-roles")
    public IAMUserRoleDto pullUserRole(@RequestBody RequestDto<PageDto> infoDto){
        CurrentUserHolder.setUser("IAM");
        return iamRoleService.pullUserRole(infoDto);
    }
}
