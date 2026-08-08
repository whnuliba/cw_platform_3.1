package com.chr.message;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.concurrent.SuccessCallback;

import java.text.MessageFormat;

/**
 * @Author: wanghao
 * @Description: KafkaConsumer
 * @Date: Create in 13:50 2023/7/14
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Component
public class KafkaRegConsumer {
    @Autowired
    KafkaDynamicConsumer kafkaDynamicConsumer;
    public void register(String topics, String groupId, SuccessCallback<ConsumerRecord> successCallback) throws ClassNotFoundException {
        KafkaConsumer kafkaConsumer = kafkaDynamicConsumer.createConsumer(topics,groupId);
        KafkaConsumerTask.addConsumerTask(groupId,kafkaConsumer,result->{
            successCallback.onSuccess(result);
        });
    }

    public void register(String topics, SuccessCallback<ConsumerRecord> successCallback) throws ClassNotFoundException {
        KafkaConsumer kafkaConsumer = kafkaDynamicConsumer.createConsumer(topics);
        KafkaConsumerTask.addConsumerTask(topics,kafkaConsumer,result->{
            successCallback.onSuccess(result);
        });
    }

    public void unRegister(String topics, String groupId){
        KafkaConsumerTask.removeConsumerTask(groupId);
    }

    public void unRegister(String topics){
        KafkaConsumerTask.removeConsumerTask(topics);
    }
}
