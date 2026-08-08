package com.cw.base.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: wanghao
 * @Description: GlobalMainConfig
 * @Date: Create in 11:55 2024/5/7
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
@Configuration
public class GlobalMainConfig {
    @Value("${global.main-project-name:}")
    private String globalMainProjectName;

    public String getGlobalMainProjectName() {
        return globalMainProjectName;
    }
}
