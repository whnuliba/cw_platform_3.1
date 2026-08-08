package com.chr.project.cyc.startup.client;

/**
 * @Class ShareData
 * @author: wanghao
 * @Date:2021/12/29 14:44
 * @Version 1.0
 */
public class ShareData {
    private volatile int env = 1;
    private static ShareData shareData = new ShareData();
    public synchronized void setEnv(int c){
          this.env=c;
    }
    public int getEnv(){
    return this.env;
    }
    public static ShareData getShareData(){
        return shareData;
    }
}
