package com.chr.message;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.util.concurrent.FailureCallback;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;
import org.springframework.util.concurrent.SuccessCallback;

/**
 * @Author: wanghao
 * @Description: KafkaClient
 * @Date: Create in 10:20 2023/7/14
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Component
public class KafkaProducer {
    @Autowired
    private KafkaTemplate<String,Object> kafkaTemplate;
    public void producer(String topics, String message, SuccessCallback<SendResult<String,Object>> success, FailureCallback failure){
         kafkaTemplate.send(topics,message).addCallback(res ->{
              success.onSuccess(res);
        },fail ->{
            failure.onFailure(fail);
        });
    }
    public void  producer(String topics, String message, ListenableFutureCallback<SendResult<String, Object>> futureCallback){
         kafkaTemplate.send(topics,message).addCallback(futureCallback);
    }

    public ListenableFuture  producer(String topics, String message){
       return kafkaTemplate.send(topics,message);
    }
    //消费者


}
