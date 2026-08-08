package com.chr.project.square.fms.his.base;

import com.chr.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.text.SimpleDateFormat;
import java.util.Date;

public class HisBaseEntity extends BaseEntity {
    private String tbSuffix;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间
    public String getTbSuffix(Date date) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy");
        if(date==null)
            date = new Date();
        return  dateFormat.format(date).equals("2021")?"2022":dateFormat.format(date);
    }

    public String getTbSuffix() {
        return tbSuffix;
    }

    public void setTbSuffix(Date date) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy");
        if(date==null)
            date = new Date();
        this.tbSuffix = dateFormat.format(date).equals("2021")?"2022":dateFormat.format(date);
    }
    public Date getBTime() {
        return bTime;
    }

    public void setBTime(Date bTime) {
        this.bTime = bTime;
    }

    public Date getETime() {
        return eTime;
    }

    public void setETime(Date eTime) {
        this.eTime = eTime;
    }

    public HisBaseEntity() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy");
        this.tbSuffix = dateFormat.format( new Date()).equals("2021")?"2022":dateFormat.format( new Date());
    }
}
