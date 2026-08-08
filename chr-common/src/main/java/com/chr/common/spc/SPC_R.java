package com.chr.common.spc;

import java.util.List;
import java.util.Map;

/**
 * SPC_r
 * 2022/10/24 9:25
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * mes
 */
public class SPC_R {
    private Double ucl_r;
    private Double lcl_r;
    private Double cl_r;
    private Double sigma;

    private Double u_c;
    private Double u_b;
    private Double u_a;

    private Double l_c;
    private Double l_b;
    private Double l_a;
    private List<Double> dataSet;

    private Map<String,String> message;
    public Map<String, String> getMessage() {
        return message;
    }

    public void setMessage(Map<String, String> message) {
        this.message = message;
    }

    public void setDataSet(List<Double> dataSet) {
        this.dataSet = dataSet;
    }

    public List<Double> getDataSet() {
        return dataSet;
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

    public Double getSigma() {
        return sigma;
    }

    public void setSigma(Double sigma) {
        this.sigma = sigma;
    }

    public Double getUcl_r() {
        return ucl_r;
    }

    public void setUcl_r(Double ucl_r) {
        this.ucl_r = ucl_r;
    }

    public Double getLcl_r() {
        return lcl_r;
    }

    public void setLcl_r(Double lcl_r) {
        this.lcl_r = lcl_r;
    }

    public Double getCl_r() {
        return cl_r;
    }

    public void setCl_r(Double cl_r) {
        this.cl_r = cl_r;
    }
}
