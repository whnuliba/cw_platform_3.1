package com.chr.sso.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author
 * 菜单表
 */
@Data
public class MenuInfo extends BaseEntity implements Serializable {
    private String menuRoute;
    private String menuName;
    private String menuNameEn;
    private String menuCode;
    private String pid;
    private Integer sort;
    private Integer menuType;
    private String textIcon;
    private String menuGroup;
    private String href;
    private String orgId;
    private String component;
    private String scope;
    private String platform;
    private String udf1;
    private String udf2;
    private String udf3;
    private String udf4;
    private String udf5;
    private String udf6;
    private static final long serialVersionUID = 1L;
}
