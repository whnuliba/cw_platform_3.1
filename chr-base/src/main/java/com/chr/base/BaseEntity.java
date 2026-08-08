package com.chr.base;

import com.chr.common.CurrentUserInfoHolder;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.chr.common.CurrentUserHolder;
import lombok.Data;

import java.io.Serializable;
import java.util.*;

@Data
public class BaseEntity implements Serializable {

    private String id;
    /**创建时间*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;

    /**创建用户*/
    private String createUser;//=null== CurrentUserHolder.getCurrentUser()?null:(String)CurrentUserHolder.getCurrentUser();

    /**修改时间*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date lastModifyDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date lastModifyTime;

    /**修改用户*/
    private String lastModifyUser;//=null==CurrentUserHolder.getCurrentUser()?null:(String)CurrentUserHolder.getCurrentUser();

    /**状态(是否删除)*/
    private Integer status;

    private String roleCode;

    private String orgId;

    private String jobId;

    private String deptId;

    private String realName;

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate==null?new Date():createDate;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public Date getLastModifyDate() {
        return lastModifyDate;
    }

    public void setLastModifyDate(Date lastModifyDate) {
        this.lastModifyDate = lastModifyDate==null?new Date():lastModifyDate;
    }

    public String getLastModifyUser() {
        return lastModifyUser;
    }

    public void setLastModifyUser(String lastModifyUser) {
        this.lastModifyUser = lastModifyUser;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void saveInit(){
       this.createUser = CurrentUserHolder.getCurrentUser() == null ? null : CurrentUserHolder.getCurrentUser().toString();;
       this.lastModifyDate = new Date();
        this.lastModifyTime = new Date();
       this.createDate =this.createDate ==null? new Date():this.createDate;
        this.createTime =this.createTime==null? new Date():this.createTime;
       this.lastModifyUser = CurrentUserHolder.getCurrentUser() == null ? null : CurrentUserHolder.getCurrentUser().toString();;
        Object userInfo = CurrentUserInfoHolder.getCurrentUserInfo();
        if(userInfo!=null && userInfo instanceof Map)
        {
            Map<String,Object> userMap = (Map<String, Object>) userInfo;
            if(userMap.containsKey("deptId"))
                this.deptId =userMap.get("deptId").toString();
            if(userMap.containsKey("realName"))
                this.realName =userMap.get("realName").toString();
            if(userMap.containsKey("orgId"))
                this.orgId =userMap.get("orgId").toString();
            if(userMap.containsKey("jobId"))
                this.jobId =userMap.get("jobId").toString();

            if(userMap.containsKey("roles"))
            {
                List<String> roleStr = new ArrayList<>();
                Object roles = userMap.get("roles");
                if(roles!=null && roles instanceof List){
                    List<Object> ls = (List<Object>) roles;
                    for (Object c :ls){

                        if(c!=null && c instanceof Map && ((Map) c).containsKey("roleCode") && ((Map<String, Object>) c).get("roleCode")!=null){
                            roleStr.add(((Map<String, Object>) c).get("roleCode").toString());
                        }
                    }
                }
                if(roleStr.size()>0)
                     this.roleCode=String.join(",",roleStr);
            }
        }

    }

    public void updateInit(){
        this.lastModifyDate = new Date();
        this.lastModifyTime = new Date();
        this.lastModifyUser = CurrentUserHolder.getCurrentUser() == null ? null : CurrentUserHolder.getCurrentUser().toString();
    }

}
