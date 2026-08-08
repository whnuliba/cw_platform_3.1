package com.cw.base.model;

import lombok.Data;

/**
 * @Author: wanghao
 * @Description: OperFileDto
 * @Date: Create in 13:13 2024/4/18
 * @Modified by: USER
 * @ProjectName: cw-pms-4.0.0
 */
@Data
public class HandleFileDto<T> {
    private String fileName;
    private T details;
}
