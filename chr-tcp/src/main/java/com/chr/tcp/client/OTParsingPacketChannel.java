package com.chr.tcp.client;

import com.chr.tcp.protocol.CurrentReadBuffer;
import com.chr.tcp.protocol.OTDataBaseFrame;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: wanghao
 * @Description: OTParsingPacketChannel
 * @Date: Create in 11:06 2023/7/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class OTParsingPacketChannel {
    private static Map<String, OTDataBaseFrame> dataChn = new ConcurrentHashMap();
    public static OTDataBaseFrame getChannel(String chId){
        if(dataChn.containsKey(chId)){
            return dataChn.get(chId);
        }
        OTDataBaseFrame currentReadBuffuer = new OTDataBaseFrame();
        dataChn.put(chId, currentReadBuffuer);
        return currentReadBuffuer;
    }
    public static void removeChannel(String chId){
        if(dataChn.containsKey(chId)){
            dataChn.remove(chId);
        }
    }
}
