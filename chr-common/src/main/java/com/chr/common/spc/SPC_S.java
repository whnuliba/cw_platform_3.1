package com.chr.common.spc;

import java.util.List;
import java.util.Map;

/**
 * SPC_S
 * 2022/10/25 15:48
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class SPC_S {
    private Double ucl_s;
    private Double lcl_s;
    private Double cl_s;
    private Double sigma;

    private Double u_c;
    private Double u_b;
    private Double u_a;

    private Double l_c;
    private Double l_b;
    private Double l_a;


    private Map<String,String> message;
    public Map<String, String> getMessage() {
        return message;
    }

    public void setMessage(Map<String, String> message) {
        this.message = message;
    }
    private List<Double> dataSet;

    public Double getUcl_s() {
        return ucl_s;
    }

    public void setUcl_s(Double ucl_s) {
        this.ucl_s = ucl_s;
    }

    public Double getLcl_s() {
        return lcl_s;
    }

    public void setLcl_s(Double lcl_s) {
        this.lcl_s = lcl_s;
    }

    public Double getCl_s() {
        return cl_s;
    }

    public void setCl_s(Double cl_s) {
        this.cl_s = cl_s;
    }

    public Double getSigma() {
        return sigma;
    }

    public void setSigma(Double sigma) {
        this.sigma = sigma;
    }

    public Double getU_c() {
        return u_c;
    }

    public void setU_c(Double u_c) {
        this.u_c = u_c;
    }

    public Double getU_b() {
        return u_b;
    }

    public void setU_b(Double u_b) {
        this.u_b = u_b;
    }

    public Double getU_a() {
        return u_a;
    }

    public void setU_a(Double u_a) {
        this.u_a = u_a;
    }

    public Double getL_c() {
        return l_c;
    }

    public void setL_c(Double l_c) {
        this.l_c = l_c;
    }

    public Double getL_b() {
        return l_b;
    }

    public void setL_b(Double l_b) {
        this.l_b = l_b;
    }

    public Double getL_a() {
        return l_a;
    }

    public void setL_a(Double l_a) {
        this.l_a = l_a;
    }

    public List<Double> getDataSet() {
        return dataSet;
    }

    public void setDataSet(List<Double> dataSet) {
        this.dataSet = dataSet;
    }
}
