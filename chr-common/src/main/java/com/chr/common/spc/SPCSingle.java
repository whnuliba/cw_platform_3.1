package com.chr.common.spc;

import java.util.List;

/**
 * SPCXbar
 * 2022/10/24 9:13
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * mes
 */
public class SPCSingle {
    private double r_;
    private double x_;
    private double s;
    //极差集合
    private List<Double> rList;
    //极差均值集合
    private List<Double> aList;

    private Double sigma;

    public List<Double> getrList() {
        return rList;
    }

    public void setrList(List<Double> rList) {
        this.rList = rList;
    }

    public List<Double> getaList() {
        return aList;
    }

    public void setaList(List<Double> aList) {
        this.aList = aList;
    }

    public Double getSigma() {
        return sigma;
    }

    public void setSigma(Double sigma) {
        this.sigma = sigma;
    }


    public double getS() {
        return s;
    }

    public void setS(double s) {
        this.s = s;
    }

    public double getX_() {
        return x_;
    }

    public void setX_(double x_) {
        this.x_ = x_;
    }
}

