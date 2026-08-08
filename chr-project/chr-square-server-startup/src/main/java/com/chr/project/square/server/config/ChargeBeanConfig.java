package com.chr.project.square.server.config;

import com.chr.project.square.server.MyConstant;
import com.chr.project.square.server.biz.square.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wanghao
 * @date 2021/8/12 10:49
 * VERSION 1.0
 */
@Configuration
public class ChargeBeanConfig {
    @Bean(name= MyConstant.BEAN_CHARGE_RESULT)
    public ChargeResultUploadService chargeResultUploadService(){
        return new ChargeResultUploadService();
    }
    @Bean(name=MyConstant.BEAN_POINTS_FOR_RESULT)
    public PointsForResultUploadService pointsForResultUploadService(){
        return new PointsForResultUploadService();
    }
    @Bean(name=MyConstant.BEAN_SOC_RESULT)
    public SOCResultUploadService socResultUploadService(){
        return new SOCResultUploadService();
    }
    @Bean(name=MyConstant.BEAN_SUP_ELE_RESULT)
    public SupEleResultUploadService supEleResultUploadService(){
        return new SupEleResultUploadService();
    }

    //手工上传数据部分
    @Bean(name= MyConstant.BEAN_HAND_CHARGE_RESULT)
    public HandleUploadChargeResultService handleUploadChargeResultService(){
        return new HandleUploadChargeResultService();
    }
    @Bean(name=MyConstant.BEAN_HAND_POINTS_FOR_RESULT)
    public HandleUploadPointsForResultService handleUploadPointsForResultService(){
        return new HandleUploadPointsForResultService();
    }
    @Bean(name=MyConstant.BEAN_HAND_SUP_ELE_RESULT)
    public HandleUploadSupEleResultService handleUploadSupEleResultService(){
        return new HandleUploadSupEleResultService();
    }
    //ocv1手工数据上传
    @Bean(name= MyConstant.BEAN_HAND_OCV1_RESULT)
    public HandleUploadOcv1Service handleUploadOcv1Service(){
        return new HandleUploadOcv1Service();
    }
    //ocv2手工数据上传
    @Bean(name=MyConstant.BEAN_HAND_OCV2_RESULT)
    public HandleUploadOcv2Service handleUploadOcv2Service(){
        return new HandleUploadOcv2Service();
    }
    //ocv3手工数据上传
    @Bean(name=MyConstant.BEAN_HAND_OCV3_RESULT)
    public HandleUploadOcv3Service handleUploadOcv3Service(){ return new HandleUploadOcv3Service(); }
    //dcir手工数据上传
    @Bean(name=MyConstant.BEAN_HAND_DCIR_RESULT)
    public HandleUploadDcirService dcirResultUploadService(){
        return new HandleUploadDcirService();
    }

}
