package com.chr.sso.entity;

import lombok.Data;

/**
 * @Author: wanghao
 * @Description: ColumnRoleListDto
 * @Date: Create in 8:31 2024/3/6
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
@Data
public class ColumnRoleList {
    private String columnName;
    private String tableName;
    private String bizCode;
    private String tableMapper;
    private String tableType;
}
