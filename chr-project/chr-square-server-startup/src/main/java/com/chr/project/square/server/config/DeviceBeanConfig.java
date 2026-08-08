package com.chr.project.square.server.config;

import com.chr.project.square.server.Device;
import com.chr.project.square.server.MyConstant;
import com.chr.project.square.server.biz.square.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wanghao
 * @date 2021/6/28 13:37
 * VERSION 1.0
 */
@Configuration
public class DeviceBeanConfig {
    /**
     * 一次注液上报结果数据
     * @return
     */
    @Bean(name=MyConstant.BEAN_FIRST_LIQUID)
    public Device firstLiquidService(){
        return new FirstLiquidService();
    }
    /**
     * 二次注液上报结果数据
     * @return
     */
    @Bean(name= MyConstant.BEAN_SECOND_LIQUID)
    public Device secondUploadCellService(){
        return new SecondLiquidService();
    }
    /**
     * MES下发电芯数据
     * @return
     */
    @Bean(name=MyConstant.BEAN_FIRST_UPLOAD_CELL)
    public Device firstUploadCellService(){
        return new UploadCellService();
    }

    /**
     * MES下发工单数据
     * @return
     */
    @Bean(name=MyConstant.BEAN_FIRST_UPLOAD_ORDER)
    public Device firstUploadOrderService(){
        return new UploadOrderService();
    }

    //设备报警上传
    @Bean(name=MyConstant.BEAN_UPLOAD_DEVICEALARM)
    public Device deviceAlarmUploadService(){
        return new UploadDeviceAlarmService();
    }
    //设备实时状态上传
    @Bean(name=MyConstant.BEAN_UPLOAD_DEVICEAREALTIMESTATE)
    public Device deviceRealTimeStateUploadService(){
        return new UpLoadDeviceRealTimeStateService();
    }
    //设备OEE上传
    @Bean(name=MyConstant.BEAN_UPLOAD_DEVICEPERFORMANCE)
    public Device deviceDevicePerformanceService(){
        return new UploadDevicePerformanceService();
    }
    //包膜数据上传
    @Bean(name=MyConstant.BEAN_COATING_RESULT)
    public UploadCoatingResultService uploadCoatingResultService(){
        return new UploadCoatingResultService();
    }
    //氦检数据上传
    @Bean(name=MyConstant.BEAN_HECHECK_RESULT)
    public UploadHeCheckProcessService uploadHeCheckProcessService(){
        return new UploadHeCheckProcessService();
    }
    //激光焊接数据上传
    @Bean(name=MyConstant.BEAN_LASERWELD_RESULT)
    public UploadLaserWeldResultService uploadLaserWeldResultService(){
        return new UploadLaserWeldResultService();
    }
}
