package com.chr.project.square.server.config;

import com.chr.project.square.server.MyConstant;
import com.chr.project.square.server.biz.square.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ClassName ProcessBeanConfig
 * Description 处理进出站工艺相关的bean配置
 * Create by 王浩
 * Date 2021/7/5 14:26
 */
@Configuration
public class ProcessBeanConfig {
    /**
     *  通过电芯判断入站
     * @return
     */
    @Bean(name = MyConstant.BEAN_IN_STATION_CHECK_CELL)
    public InStationCheckService inStationCheckService(){
        return new InStationCheckService();
    }

    /**
     *  通过托盘判断入站 added by muwm 2021-10-21
     * @return
     */
    @Bean(name = MyConstant.BEAN_IN_STATION_TRAY_CHECK_CELL)
    public InStationTrayCheckService inStationTrayCheckService(){
        return new InStationTrayCheckService();
    }

    /**
     * 托盘出库前的出站校验
     * @return
     */
    @Bean(name = MyConstant.BEAN_OUT_STATION_CHECK_TRAY)
    public PltOutStationCheckService PltOutStationCheckService(){
        return new PltOutStationCheckService();
    }

    /**
     * 设备请求工艺
     * @return
     */
    @Bean(name=MyConstant.BEAN_REQUEST_PROCESS)
    public RequestProcessService requestProcessService(){return  new RequestProcessService();}
    /**
     * 设备请求多个工艺参数
     * @return
     */
    @Bean(name= MyConstant.BEAN_REQUEST_PROCESS_STANDTIME)
    public RequestProcessStandTimeService requestProcessStandTimeService(){return  new RequestProcessStandTimeService();}


    /**
     * 充放电入栈校验
     * @return
     */
    @Bean(name=MyConstant.BEAN_CHARGE_IN_CHECK)
    public ChargeInStationService chargeInStationService(){return  new ChargeInStationService();}

    /**
     * 托盘电芯信息校验
     * @return
     */
    @Bean(name = MyConstant.BEAN_CHECK_PLT_CELL_INFO)
    public CheckPltCellInfoService checkPltCellInfoService(){return new CheckPltCellInfoService();}
}
