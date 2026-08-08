package com.chr.project.square.server.config;

import com.chr.project.square.server.MyConstant;
import com.chr.project.square.server.biz.square.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wanghao
 * @date 2021/8/14 13:35
 * VERSION 1.0
 */
@Configuration
public class Mes2FmsConfig {
   @Bean(name= MyConstant.BEAN_PRODUCT_MAIN_DATA)
   public UploadProductMainDataService uploadProductMainDataService(){
       return new UploadProductMainDataService();
   }
   @Bean(name=MyConstant.BEAN_UPLOAD_BOM)
   public UploadBomService uploadBomService(){
      return new UploadBomService();
   }
   @Bean(name=MyConstant.BEAN_UPLOAD_CANCEL_FILTER)
   public UploadCancelCellFilterInfoService uploadCancelCellFilterInfoService(){
      return new UploadCancelCellFilterInfoService();
   }
   @Bean(name=MyConstant.BEAN_UPDATE_FIRST_WEIGHT)
   public UpdateFirstLiquidWeightService updateFirstLiquidWeightService(){
     return new UpdateFirstLiquidWeightService();
   }
   @Bean(name = MyConstant.BEAN_UPDATE_ORDER)
   public UpdateOrderInfoService updateOrderInfoService(){
      return new UpdateOrderInfoService();
   }
}
