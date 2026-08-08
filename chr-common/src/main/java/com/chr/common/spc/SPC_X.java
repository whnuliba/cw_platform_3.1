package com.chr.common.spc;

import java.util.List;
import java.util.Map;

/**
 * SPC
 * 2022/10/24 9:21
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * mes
 */
public class SPC_X {
    private Double ucl_x;
    private Double lcl_x;
    private Double cl_x;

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
    public List<Double> getDataSet() {
        return dataSet;
    }

    public void setDataSet(List<Double> dataSet) {
        this.dataSet = dataSet;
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

    public Double getUcl_x() {
        return ucl_x;
    }

    private Double sigma;

    public Double getSigma() {
        return sigma;
    }

    public void setSigma(Double sigma) {
        this.sigma = sigma;
    }
    public void setUcl_x(Double ucl_x) {
        this.ucl_x = ucl_x;
    }

    public Double getLcl_x() {
        return lcl_x;
    }

    public void setLcl_x(Double lcl_x) {
        this.lcl_x = lcl_x;
    }

    public Double getCl_x() {
        return cl_x;
    }

    public void setCl_x(Double cl_x) {
        this.cl_x = cl_x;
    }
}
