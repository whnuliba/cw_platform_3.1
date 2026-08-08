package com.chr.external.service;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseUtil;
import com.chr.common.*;
import com.chr.common.exception.BussinessException;
import com.chr.common.utils.LogUtils;
import com.chr.external.common.*;
import com.chr.security.module.dto.ChangeUserPwdDto;
import com.chr.security.module.entity.Department;
import com.chr.security.module.entity.JobInfo;
import com.chr.security.module.entity.UserInfo;
import com.chr.security.module.mapper.JobInfoMapper;
import com.chr.security.module.service.DepartmentService;
import com.chr.security.module.service.JobInfoService;
import com.chr.security.module.service.UserInfoService;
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
 * IAMUserInfoService
 * 2023/3/21 8:29
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * intell-plant
 */
@Service
public class IAMUserInfoService {
    @Autowired
    private UserInfoService userInfoService;
    @Autowired
    private JobInfoService jobInfoService;
    @Autowired
    private JobInfoMapper jobInfoMapper;
    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private IAMUtils iamUtils;
    @Autowired
    private RedissonClient redissonClient;

    public IAMResponse<String> changeUserPwd(RequestDto<IAMUserPwdDto> infoDto) {
        IAMResponse<String> response = new IAMResponse<>();
        IAMResponse.InnerResult<String> innerResult = new IAMResponse.InnerResult<>();
        response.setResult(innerResult);
        response.setCode(0);
        response.setMsg("成功");
        response.setEsRequestid(infoDto.getRequestid());
        if (infoDto == null) {
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("上传的用户信息为空");
            return response;
        }
        LogUtils.getInstance(this.getClass()).info("修改密码"+JSON.toJSONString(infoDto));

        List<RequestDto.IAMData<IAMUserPwdDto>> users = infoDto.getDatas();
        if (users == null || users.size() == 0) {
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("上传的用户信息为空");
            return response;
        }
        RLock lock = redissonClient.getLock("SAAS:COMMON:IAM:USER_PWD");
        try {
            if (lock.tryLock(60, 120, TimeUnit.SECONDS)) {
                try {
                    List<ChangeUserPwdDto> changeUserPwdDtos = new ArrayList<>();
                    IAMRequestDto iamRequestDto = iamUtils.getAppInfo();
                    for (RequestDto.IAMData<IAMUserPwdDto> u : users) {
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
                        IAMUserPwdDto iamUserPwdDto = u.getDATA();
                        if (!StringUtil.isNoneEmpty(iamUserPwdDto.getACCOUNT_ID())) {
                            innerResult.setCode("INVALID_APP");
                            innerResult.setMsg("修改密码的用户为空");
                            return response;
                        }
                        if (!StringUtil.isNoneEmpty(iamUserPwdDto.getPASSWORD())) {
                            innerResult.setCode("INVALID_APP");
                            innerResult.setMsg("修改密码的密码为空");
                            return response;
                        }
                        ChangeUserPwdDto changeUserPwdDto = new ChangeUserPwdDto();
                        try {
                            changeUserPwdDto.setNewPassword(IAMAESUtils.decrypt(iamUserPwdDto.getPASSWORD(), iamUtils.getEcbKey()));
                        } catch (Exception e) {
                            innerResult.setCode("INVALID_APP");
                            innerResult.setMsg("AES密码解密失败" + e.getMessage());
                            return response;
                        }
                        changeUserPwdDto.setUserName(iamUserPwdDto.getACCOUNT_ID());
                        changeUserPwdDtos.add(changeUserPwdDto);
                    }
                    List<String> errorUser = new ArrayList<>();
                    for (ChangeUserPwdDto changeUserPwdDto : changeUserPwdDtos) {
                        if (userInfoService.resetPwd(changeUserPwdDto) <= 0) {
                            errorUser.add(changeUserPwdDto.getUserName());
                        }
                    }
                    if (errorUser.size() == changeUserPwdDtos.size()) {
                        innerResult.setCode("INVALID_APP");
                        innerResult.setMsg("同步用户全部失败");
                        return response;
                    }
                    innerResult.setCode("SUCCESS");
                    if (errorUser.size() > 0) {
                        innerResult.setMsg("存在更新失败的用户，可能是用户不存在或者密码没有发生变化");
                        innerResult.setDatas(String.join(",", errorUser));
                    } else {
                        innerResult.setMsg("全部同步成功");
                    }
                    return response;
                } catch (Exception ex) {
                    innerResult.setCode("INVALID_APP");
                    innerResult.setMsg("修改密码失败" + ex.getMessage());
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

    public IAMResponse<String> createOrUpdateUser(IAMUserInfoDto infoDto) {
        IAMResponse<String> response = new IAMResponse<>();
        IAMResponse.InnerResult<String> innerResult = new IAMResponse.InnerResult<>();
        response.setResult(innerResult);
        response.setCode(0);
        response.setMsg("成功");
        response.setEsRequestid(infoDto.getRequestid());
        if (infoDto == null) {
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("上传的用户信息为空");
            return response;
        }
        LogUtils.getInstance(this.getClass()).info("上传用户"+JSON.toJSONString(infoDto));
        List<IAMUserInfoDto.IAMUserData> users = infoDto.getDatas();
        if (users == null || users.size() == 0) {
            innerResult.setCode("INVALID_APP");
            innerResult.setMsg("上传的用户信息为空");
            return response;
        }
        RLock lock = redissonClient.getLock("SAAS:COMMON:IAM:USER");
        try {
            if (lock.tryLock(60, 120, TimeUnit.SECONDS)) {
                try {
                    IAMRequestDto iamRequestDto = iamUtils.getAppInfo();
                    List<UserInfo> uploadUserList = new ArrayList<>();
                    List<String> jobNos = users.stream().map(c -> c.getDATA().getPOST_CODE()).collect(Collectors.toList());
                    List<String> deptCodes = users.stream().map(c -> c.getDATA().getDEPT_CODE()).collect(Collectors.toList());
                    List<String> userNames = users.stream().map(c -> c.getDATA().getACCOUNT_ID()).collect(Collectors.toList());
                    List<UserInfo> userInfoList = userInfoService.queryUserByUserNames(userNames);
                    List<JobInfo> jobInfoList = jobInfoService.selectJobByNos(jobNos);
                    List<Department> departmentList = departmentService.selectByDeptCodes(deptCodes);
                    Map<String, UserInfo> userInfoMap = userInfoList.stream().collect(Collectors.toMap(UserInfo::getUserName, v -> v, (k1, k2) -> k2));
                    Map<String, JobInfo> jobInfoMap = jobInfoList.stream().collect(Collectors.toMap(JobInfo::getJobNo, v -> v, (k1, k2) -> k2));
                    Map<String, Department> departmentMap = departmentList.stream().collect(Collectors.toMap(Department::getDeptCode, v -> v, (k1, k2) -> k2));

                    for (IAMUserInfoDto.IAMUserData u : users) {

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
                            if (!StringUtil.isNoneEmpty(iamRequestDto.getAPP_ID()) || !StringUtil.isNoneEmpty(iamRequestDto.getSECRET())) {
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

                        UserInfo userInfo = new UserInfo();
                        if (u.getDATA() == null) {
                            innerResult.setCode("INVALID_APP");
                            innerResult.setMsg("存在用户为空的数据");
                            return response;
                        }
                        IAMUserInfoDto.IAMUserDts _data = u.getDATA();
                        if (!StringUtil.isNoneEmpty(_data.getACCOUNT_ID())) {
                            innerResult.setCode("INVALID_APP");
                            innerResult.setMsg("存在用户为空的数据");
                            return response;
                        }
                        userInfo.setUserName(_data.getACCOUNT_ID());
                        userInfo.setEmail(_data.getEMAIL());
                        userInfo.setRealName(_data.getNAME());
                        userInfo.setCreateUser("IAM");
                        userInfo.setLoginUser(_data.getACCOUNT_ID());
                        userInfo.setMobile(_data.getMOBILE());
                        userInfo.setDeptCode(_data.getDEPT_CODE());
                        Integer sex = _data.getSEX();
                        userInfo.setSex(sex==null?2:sex==1?0:1);
                        userInfo.setStatus(_data.getSTATUS() == 1 ? 0 : 1);
                        userInfo.setUseState(_data.getSTATUS() == 1 ? 0 : 1);
                        try {
                            userInfo.setPassword(IAMAESUtils.decrypt(_data.getPASSWORD(), iamUtils.getEcbKey()));
                        } catch (Exception e) {
                            innerResult.setCode("INVALID_APP");
                            innerResult.setMsg("AES密码解密失败" + e.getMessage());
                            return response;
                        }
                        if (departmentMap.containsKey(_data.getDEPT_CODE()) && departmentMap.get(_data.getDEPT_CODE()) != null) {
                            userInfo.setDeptId(departmentMap.get(_data.getDEPT_CODE()).getId());
                        }else{
                            throw new BussinessException("创建用户部门不能为空"+_data.getDEPT_CODE());
                        }
                        Department department = departmentMap.get(_data.getDEPT_CODE());
                        //判断岗位
                        if(_data.getPOST_CODE()==null)
                            throw new BussinessException("用户"+_data.getNAME()+"岗位不能为空");
                        if (jobInfoMap.containsKey(_data.getPOST_CODE()) && jobInfoMap.get(_data.getPOST_CODE()) != null) {
                            userInfo.setJobId(jobInfoMap.get(_data.getPOST_CODE()).getId());
                        }else{
                            //不存在就创建
                            JobInfo jobInfo = new JobInfo();
                            jobInfo.setJobName(_data.getPOST_NAME());
                            jobInfo.setJobNo(_data.getPOST_CODE());
                            jobInfo.setOrgId(department.getOrgId());
                            jobInfo.setScope("1");
                            jobInfo.setJobDesc(_data.getPOST_NAME());
                            String id = BaseUtil.getUUID();
                            jobInfo.setId(id);
                            jobInfo.saveInit();
                            jobInfoMapper.insert(jobInfo);
                            jobInfoMap.put(_data.getPOST_CODE(),jobInfo);
                            jobInfoList.add(jobInfo);
                            userInfo.setJobId(id);
                        }
                        uploadUserList.add(userInfo);
                    }
                    //更新用户部分，判断是新增还是更新
                    List<String> errorUser = new ArrayList<>();
                    for (UserInfo u : uploadUserList) {
                        if (userInfoMap.containsKey(u.getUserName()) && userInfoMap.get(u.getUserName()) != null) {
                            //更新部分
                            UserInfo _user = userInfoMap.get(u.getUserName());
                            u.setId(_user.getId());
                            u.setCreateTime(_user.getCreateTime());
                            u.setCreateUser(_user.getCreateUser());
                        }
                        if (userInfoService.save(u) <= 0) {
                            //跟新失败的用户
                            errorUser.add(u.getUserName());
                        }
                    }
                    if (errorUser.size() == uploadUserList.size()) {
                        innerResult.setCode("INVALID_APP");
                        innerResult.setMsg("同步用户全部失败");
                        return response;
                    }
                    innerResult.setCode("SUCCESS");
                    if (errorUser.size() > 0) {
                        innerResult.setMsg("存在失败的用户");
                        innerResult.setDatas(String.join(",", errorUser));
                    } else {
                        innerResult.setMsg("全部同步成功");
                    }
                    return response;
                } catch (Exception ex) {
                    LogUtils.getInstance(this.getClass()).error("同步用户失败" + ex.getMessage());
                    innerResult.setCode("INVALID_APP");
                    innerResult.setMsg("创建用户失败" + ex.getMessage());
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
