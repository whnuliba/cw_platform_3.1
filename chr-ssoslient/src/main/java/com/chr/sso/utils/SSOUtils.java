package com.chr.sso.utils;

import com.chr.common.*;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.sso.entity.*;

import java.util.List;
import java.util.Map;

/**
 * @description: some desc
 * @className ProductUser
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/11/13 15:27
 */
public class SSOUtils {
    public static String getUser(){
        Object o = CurrentUserHolder.getCurrentUser();
        if(o==null)
            return null;
        else
            return o.toString();
    }

    public static UserInfo getUserInfo(){
        Object o = CurrentUserInfoHolder.getCurrentUserInfo();
        if(o==null)
            return null;
        if(o instanceof Map){
            try{
                String json = MyObjectUtils.serialize(o);
                UserInfo myUserInfo = MyObjectUtils.deserialize(json,UserInfo.class);
                return myUserInfo;
            }catch (Exception ex){
                return null;
            }
        }
        return null;
    }


    public static Result createBatchMenu(List<MenuInfo> menuInfos){
        if(menuInfos==null || menuInfos.size()==0){
            throw new BussinessException("参数不能为空");
        }
        UserUtils utils = (UserUtils) ApplicationContextUtils.getBean(UserUtils.class);
        return utils.createBatchMenu(menuInfos);
    }

    public static Department getDepartment(){
        UserInfo myUserInfo = getUserInfo();
        if(myUserInfo==null)
            return null;
        UserUtils utils = (UserUtils) ApplicationContextUtils.getBean(UserUtils.class);
        if(utils==null)
            return null;
        return utils.userDepartment(myUserInfo.getDeptId());
    }

    public static Department getDepartment(String deptId){
        if(deptId==null)
            return null;
        UserUtils utils = (UserUtils) ApplicationContextUtils.getBean(UserUtils.class);
        if(utils==null)
            return null;
        return utils.userDepartment(deptId);
    }

    public static String getDepartmentNo(){
        Department department = getDepartment();
        if(department==null)
            return null;
        return department.getDeptCode();
    }

    public static UserInfo getUser(String user){
        if(!StringUtil.isNoneEmpty(user))
            return null;
        UserUtils utils = (UserUtils) ApplicationContextUtils.getBean(UserUtils.class);
        if(utils==null)
            return null;
        return  utils.userInfo(user);
    }

    public static List<UserInfo> getUserByUGrp(String userUGrp){
        if(!StringUtil.isNoneEmpty(userUGrp))
            return null;
        UserUtils utils = (UserUtils) ApplicationContextUtils.getBean(UserUtils.class);
        if(utils==null)
            return null;
        return  utils.userInfoByUserGrp(userUGrp);
    }


    public static List<UserInfo> userInfoByDeptId(String dept){
        if(!StringUtil.isNoneEmpty(dept))
            return null;
        UserUtils utils = (UserUtils) ApplicationContextUtils.getBean(UserUtils.class);
        if(utils==null)
            return null;
        return  utils.userInfoByDeptId(dept);
    }
    //
    public static List<UserInfo> userInfoByUserJobAndDept(String deptId,String jobId){
        if(!StringUtil.isNoneEmpty(deptId))
            return null;
        if(!StringUtil.isNoneEmpty(jobId))
            return null;
        UserUtils utils = (UserUtils) ApplicationContextUtils.getBean(UserUtils.class);
        if(utils==null)
            return null;
        return  utils.userInfoByUserJobAndDept(deptId,jobId);
    }

    public static String getDepartmentNo(String user){
        UserInfo userInfo = getUser(user);
        if(userInfo==null)
            return null;
        return userInfo.getDeptCode();
    }

    public static UserInfo getUserByMobile(String mobile){
        if(!StringUtil.isNoneEmpty(mobile))
            return null;
        UserUtils utils = (UserUtils) ApplicationContextUtils.getBean(UserUtils.class);
        if(utils==null)
            return null;
        return  utils.userInfoByMobile(mobile);
    }

    public static FieldRoleAuthority userRoleColumns(String userName, String bizCode){
        if(!StringUtil.isNoneEmpty(userName))
            return null;
        if(!StringUtil.isNoneEmpty(bizCode))
            return null;
        UserUtils utils = (UserUtils) ApplicationContextUtils.getBean(UserUtils.class);
        if(utils==null)
            return null;
        return  utils.userRoleColumns(userName,bizCode,null,null);
    }

    public static FieldRoleAuthority userRoleColumns(String userName, String dbName,String tableName){
        if(!StringUtil.isNoneEmpty(userName))
            return new FieldRoleAuthority(false);
        if(!StringUtil.isNoneEmpty(dbName) || !StringUtil.isNoneEmpty(tableName))
            return new FieldRoleAuthority(false);
        UserUtils utils = (UserUtils) ApplicationContextUtils.getBean(UserUtils.class);
        if(utils==null)
            return new FieldRoleAuthority(false);
        return  utils.userRoleColumns(userName,null,dbName,tableName);
    }
}
