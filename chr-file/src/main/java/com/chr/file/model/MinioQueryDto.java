package com.chr.file.model;

import lombok.Data;

import java.util.Map;

/**
 * @Author: wanghao
 * @Description: MinioQueryDto
 * @Date: Create in 9:29 2024/4/19
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
@Data
public class MinioQueryDto {
    private String bucket;
    private String prefix;
    private boolean recursive;
    private Map<String,String> extraHeaders;
    private Map<String,String> extraQueryParams;
}
