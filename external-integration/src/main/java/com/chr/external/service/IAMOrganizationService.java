package com.chr.external.service;

import com.alibaba.fastjson.JSON;
import com.chr.common.CurrentUserHolder;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.utils.LogUtils;
import com.chr.external.common.*;
import com.chr.security.common.AuthConstant;
import com.chr.security.module.entity.Department;
import com.chr.security.module.entity.Organization;
import com.chr.security.module.service.DepartmentService;
import com.chr.security.module.service.OrganizationService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * IAMOrganizationService
 * 2023/3/21 12:50
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Service
public class IAMOrganizationService {
    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private OrganizationService organizationService;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private IAMUtils iamUtils;

    public IAMResponse createOrUpdate(RequestDto<IAMOrgDto> infoDto) {
        IAMResponse<String> response = new IAMResponse<>();
        IAMResponse.InnerResult<String> innerResult = new IAMResponse.InnerResult<>();
        response.setResult(innerResult);
        response.setCode(0);
        response.setMsg("成功");
        response.setEsRequestid(infoDto.getRequestid());
        if (infoDto == null) {
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("上传的组织信息为空");
            return response;
        }
        LogUtils.getInstance(this.getClass()).info("上传部门"+ JSON.toJSONString(infoDto));
        List<RequestDto.IAMData<IAMOrgDto>> users = infoDto.getDatas();
        if (users == null || users.size() == 0) {
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("上传的组织信息为空");
            return response;
        }
        RLock lock = redissonClient.getLock("SAAS:COMMON:IAM:ORG");
        try {
            if (lock.tryLock(60, 120, TimeUnit.SECONDS)) {
                try {
                    List<Department> updateDepts = new ArrayList<>();
                    IAMRequestDto iamRequestDto = iamUtils.getAppInfo();
                    List<String> orgCodes = users.stream().map(c -> c.getDATA().getPRIMARY_SECTOR()).distinct().collect(Collectors.toList());
                    List<String> pDeptCodes = users.stream().map(c -> c.getDATA().getPARENT_SN()).distinct().collect(Collectors.toList());
                    List<String> deptCodes = users.stream().map(c -> c.getDATA().getSN()).distinct().collect(Collectors.toList());
                    deptCodes.addAll(pDeptCodes);
                    if(orgCodes ==null)
                        orgCodes = new ArrayList<>();
                    for (String c : pDeptCodes){
                        if(!orgCodes.contains(c))
                            orgCodes.add(c);
                    }
                    List<String> allDeptCodes = deptCodes.stream().distinct().collect(Collectors.toList());
                    List<Department> departments = departmentService.selectByDeptCodes(allDeptCodes);
                    List<Organization> organizations = organizationService.selectOrgByOrgCodes(orgCodes);
                    Map<String, Department> departmentMap = departments.stream().collect(Collectors.toMap(Department::getDeptCode, v -> v, (k1, k2) -> k2));
                    Map<String, Organization> organizationMap = organizations.stream().collect(Collectors.toMap(Organization::getOrgCode, v -> v, (k1, k2) -> k2));
                    List<String> errorUser = new ArrayList<>();
                    for (RequestDto.IAMData<IAMOrgDto> u : users) {
                        Department department = new Department();
                        if (u.getREQUEST() == null) {
                            innerResult.setCode("INVALID_REQUEST_ID");
                            innerResult.setMsg("APP请求不合法");
                            return response;
                        } else {
                            String appId = u.getREQUEST().getAPP_ID();
                            String secret = u.getREQUEST().getSECRET();
                            try {
                                secret = IAMAESUtils.decrypt(secret, iamUtils.getEcbKey());
                            } catch (Exception e) {
                                innerResult.setCode("INVALID_APP");
                                innerResult.setMsg("AES密码解密失败" + e.getMessage());
                                return response;
                            }
                            if (!StringUtil.isNoneEmpty(appId) || !StringUtil.isNoneEmpty(secret)) {
                                innerResult.setCode("INVALID_REQUEST_ID");
                                innerResult.setMsg("APP请求不合法");
                                return response;
                            }
                            if (!StringUtil.isNoneEmpty(iamRequestDto.getAPP_ID()) || !StringUtil.isNoneEmpty(iamRequestDto.getApiSecret())) {
                                innerResult.setCode("INVALID_APP");
                                innerResult.setMsg("系统未配置APP和SECRET参数");
                                return response;
                            }
                            if(!StringUtil.isNoneEmpty(iamRequestDto.getApiSecret())){
                                innerResult.setCode("INVALID_APP");
                                innerResult.setMsg("EAM未配置API-SECRET明文");
                                return response;
                            }
                            if (!iamRequestDto.getAPP_ID().trim().equals(appId.trim()) || !iamRequestDto.getApiSecret().trim().equals(secret.trim())) {
                                innerResult.setCode("INVALID_REQUEST_ID");
                                innerResult.setMsg("调用的appId["+iamRequestDto.getAPP_ID()+"|"+appId+"]或secret和本系统登记的不一致源"+secret +"注册"+iamRequestDto.getApiSecret());
                                return response;
                            }
                        }
                        IAMOrgDto iamOrgDto = u.getDATA();
                        //计算Pid
                        String pid = "";
                        String orgId = "";
                        if (!departmentMap.containsKey(iamOrgDto.getPARENT_SN())) {
                            if(!organizationMap.containsKey(iamOrgDto.getPARENT_SN())){
                                innerResult.setCode("PARENT_NOT_EXISTS");
                                innerResult.setMsg("01:父级组织或部门不存在");
                                return response;
                            }
                            orgId = organizationMap.get(iamOrgDto.getPARENT_SN()).getId();
                            pid = organizationMap.get(iamOrgDto.getPARENT_SN()).getId();
                        }else {
                            orgId = departmentMap.get(iamOrgDto.getPARENT_SN()).getOrgId();
                            pid = departmentMap.get(iamOrgDto.getPARENT_SN()).getId();
                        }
                        if(!StringUtil.isNoneEmpty(orgId) || !StringUtil.isNoneEmpty(pid)){
                            innerResult.setCode("PARENT_NOT_EXISTS");
                            innerResult.setMsg("01:父级组织或部门不存在:["+orgId+"|"+pid+"]");
                            return response;
                        }
                        department.setOrgId(orgId);
                        department.setPid(pid);
                        if (departmentMap.containsKey(iamOrgDto.getSN())) {
                            Department department1 = departmentMap.get(iamOrgDto.getSN());
                            department.setId(department1.getId());
                            department.setCreateTime(department1.getCreateTime());
                            department.setCreateUser(department1.getCreateUser());
                        } else {

                            department.setDeptCode(iamOrgDto.getSN());
                            department.setSort(iamOrgDto.getSORT_NUM());
                            department.setDeptName(iamOrgDto.getNAME());
                            department.setDeptType(AuthConstant.DEPT);
                            department.setStatus(iamOrgDto.getSTATUS());
                        }
                        updateDepts.add(department);

                    }

                    for (Department department : updateDepts) {
                        if (departmentService.save(department) <= 0) {
                            errorUser.add(department.getDeptCode());
                        }
                    }

                    if (errorUser.size() == updateDepts.size()) {
                        innerResult.setCode("INVALID_APP");
                        innerResult.setMsg("同步用户全部失败");
                        return response;
                    }
                    innerResult.setCode("SUCCESS");
                    if (errorUser.size() > 0) {
                        innerResult.setMsg("部分部分更新失败");
                        innerResult.setDatas(String.join(",", errorUser));
                    } else {
                        innerResult.setMsg("全部同步成功");
                    }
                    return response;
                } catch (Exception ex) {
                    innerResult.setCode("INVALID_APP");
                    innerResult.setMsg("部分部分更新失败" + ex.getMessage());
                    return response;
                } finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("部分部分更新失败" + e.getMessage());
            return response;
        }
        innerResult.setCode("INVALID_APP");
        innerResult.setMsg("部分部分更新失败");
        return response;
    }
}
