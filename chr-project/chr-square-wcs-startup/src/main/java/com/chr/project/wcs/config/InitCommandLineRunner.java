package com.chr.project.wcs.config;

import com.chr.common.result.ResponseEntity;
import com.chr.communication.http.HttpUtil;
import com.chr.project.square.wcs.common.WcsUrlConstant;
import com.chr.project.square.wcs.service.ConstService;
import com.chr.project.wcs.common.FmsUrlConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.wcs.config
 * @ClassName: InitCommandLineRunner
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/08 14:39
 * @Version: 1.0
 */
@Component
public class InitCommandLineRunner implements CommandLineRunner {
    @Autowired
    private ConstService constService;
    @Autowired
    private HttpUtil httpUtil;
    @Value("${PCS.URL.PATH.ROOT}")
    private String PCS_URL_PATH_ROOT;

    @Override
    public void run(String... args) throws Exception {
        constService.AllConstRefresh();
    }
}

