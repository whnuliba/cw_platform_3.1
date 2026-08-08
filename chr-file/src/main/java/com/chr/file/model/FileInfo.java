package com.chr.file.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

import com.chr.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author
 *
 */
@Data
public class FileInfo extends BaseEntity implements Serializable {

    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 文件类型
     */
    private String fileType;
    /**
     * 文件路径
     */
    private String filePath;
    /**
     * 文件别名
     */
    private String aliasName;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;
    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date editTime;
    /**
     * 创建人
     */
    private String createUser;
    /**
     * 修改人
     */
    private String editUser;
    /**
     * 文件ID
     */
    private String id;
    /**
     * 文件分组
     */
    private String fileGroup;
    /**
     * 所属组织
     */
    private String fileOrg;
    /**
     * 文件分类
     */
    private String className;
    /**
     * 文件分类2
     */
    private String className2;
    /**
     * 文件分类3
     */
    private String className3;
    /**
     * 文件大小 kb
     */
    private long fileSize;
    /**
     * 文件类型
     */
    private String contentType;

    private Map<String,String> userMeta;
    private Map<String,String> extraHeaders;
    private Map<String,String> extraQueryParams;

    private static final long serialVersionUID = 1L;
}