package com.chr.sso;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author
 *
 */
@Data
public class SysParameterDts  implements Serializable {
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
    private String paramId;

    private String paramKey;

    private String paramValue;

    private String paramDsc;


    private static final long serialVersionUID = 1L;
}
