package com.chr.tcp.client;

import com.chr.tcp.protocol.CurrentReadBuffer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ParsingPacketChannel {
	private static Map<String, CurrentReadBuffer> dataChn = new ConcurrentHashMap();
	public static CurrentReadBuffer getChannel(String chId){
		if(dataChn.containsKey(chId)){
			return dataChn.get(chId);
		}
		CurrentReadBuffer currentReadBuffuer = new CurrentReadBuffer();
		dataChn.put(chId, currentReadBuffuer);
		return currentReadBuffuer;
	}
	public static CurrentReadBuffer flushBuffer(String chId){
		CurrentReadBuffer currentReadBuffer = new CurrentReadBuffer();
		dataChn.put(chId, currentReadBuffer);
		return currentReadBuffer;
	}

	public static void removeBuffer(String chId){
		if(dataChn.containsKey(chId))
			dataChn.remove(chId);
	}

	public static void removeChannel(String chId){
		if(dataChn.containsKey(chId)){
			dataChn.remove(chId);
		}
	}

}
