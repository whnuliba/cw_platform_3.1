package com.chr.project.square.server.config;

import com.chr.project.square.server.MyConstant;
import com.chr.project.square.server.biz.cyc.OCVResultUploadService;
import com.chr.project.square.server.biz.square.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OCVDCIRBeanConfig {
    //ocv1数据上传
    @Bean(name= MyConstant.BEAN_OCV1_RESULT)
    public OCV1ResultUploadService ocv1ResultUploadService(){
        return new OCV1ResultUploadService();
    }
    //ocv2数据上传
    @Bean(name=MyConstant.BEAN_OCV2_RESULT)
    public OCV2ResultUploadService ocv2ResultUploadService(){
        return new OCV2ResultUploadService();
    }
    //ocv3数据上传
    @Bean(name=MyConstant.BEAN_OCV3_RESULT)
    public OCV3ResultUploadService ocv3ResultUploadService(){ return new OCV3ResultUploadService(); }
    //dcir数据上传
    @Bean(name=MyConstant.BEAN_DCIR_RESULT)
    public DCIRResultUploadService dcirResultUploadService(){
        return new DCIRResultUploadService();
    }
    //ocv2 用来请求ocv1的数据然后计算K值
    @Bean(name=MyConstant.BEAN_REQUEST_OCV1)
    public RequestOcv1DataService requestOcv1DataService(){
       return new RequestOcv1DataService();
    }
    @Bean(name=MyConstant.BEAN_OCV_RESULT)
    public OCVResultUploadService requestOcvDataService(){
        return new OCVResultUploadService();
    }
}
