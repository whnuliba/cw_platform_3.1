package com.chr.project.square.server.config;

import com.chr.project.square.server.MyConstant;
import com.chr.project.square.server.biz.square.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ClassName LmsBeanConfig
 * Description
 * Create by 王浩
 * Date 2021/6/30 20:34
 */
@Configuration
public class LmsBeanConfig {
    /**
     * 物流系统上报组盘数据
     * @return
     */
    @Bean(name = MyConstant.BEAN_LMS_UPLOAD_BIND_CELL)
    public CellBindService cellBindService(){
      return new CellBindService();
    }

    /**
     * 上报出入库信息
     * @return
     */
    @Bean(name = MyConstant.BEAN_LMS_UPLOAD_INOUT_INFO)
    public InOutRecordService inOutRecordService(){
        return new InOutRecordService();
    }

    /**
     * 获取托盘档位信息
     * @return
     */
    @Bean(name = MyConstant.BEAN_LMS_UPLOAD_SPIT_APPLY)
    public GetPltInfoService getPltInfoService(){
        return new GetPltInfoService();
    }

    /**
     * 物流上报解绑信息
     * @return
     */
    @Bean(name = MyConstant.BEAN_LMS_UPLOAD_UNBIND)
    public CellUnBindService cellUnBindService(){return new CellUnBindService();}

    @Bean(name = MyConstant.BEAN_EMPTY_CHECK)
    public EmptyPltCheckService emptyPltCheckService(){return new EmptyPltCheckService();}

    @Bean(name = MyConstant.BEAN_SUBMIT_CELL_SAP)
    public WmsInStorageCompleteService wmsInStorageCompleteService(){
        return new WmsInStorageCompleteService();
    }

    /***
     * 单电芯拆组盘
     * @return
     */
    @Bean(name = MyConstant.BEAN_SINGLE_SPLIT_BIND)
    public SingleCellSplitBindTrayService singleCellSplitBindTrayService(){
        return new SingleCellSplitBindTrayService();
    }
    @Bean(name = MyConstant.BEAN_CELL_COMPLETE_PROD_ORDER)
    public CellCompleteOutGenOrderService cellCompleteOutGenOrderService(){
        return new CellCompleteOutGenOrderService();
    }

}
