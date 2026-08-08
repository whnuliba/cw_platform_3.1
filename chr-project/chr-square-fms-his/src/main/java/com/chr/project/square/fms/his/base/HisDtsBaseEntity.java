package com.chr.project.square.fms.his.base;

import java.text.SimpleDateFormat;
import java.util.Date;

public class HisDtsBaseEntity {
    private String tbSuffix;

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
}
