package com.chr.sso.entity;

import lombok.Data;

/**
 * @Author: wanghao
 * @Description: ColumnRoleDto
 * @Date: Create in 8:30 2024/3/6
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
@Data
public class ColumnRole {
    private String bizCode;
    private String userName;
    private String dbName;
    private String tableName;
}
