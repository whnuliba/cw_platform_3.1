package com.chr.base;

import com.chr.common.CurrentUserHolder;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class BaseLongEntity implements Serializable {
    @JsonSerialize(using= ToStringSerializer.class)
    private Long id;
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void saveInit(){
       this.createUser = CurrentUserHolder.getCurrentUser() == null ? null : CurrentUserHolder.getCurrentUser().toString();;
       this.lastModifyDate = new Date();
        this.lastModifyTime = new Date();
       this.createDate =this.createDate ==null? new Date():this.createDate;
        this.createTime =this.createTime==null? new Date():this.createTime;
       this.lastModifyUser = CurrentUserHolder.getCurrentUser() == null ? null : CurrentUserHolder.getCurrentUser().toString();;
    }

    public void updateInit(){
        this.lastModifyDate = new Date();
        this.lastModifyTime = new Date();
        this.lastModifyUser = CurrentUserHolder.getCurrentUser() == null ? null : CurrentUserHolder.getCurrentUser().toString();
    }

}
