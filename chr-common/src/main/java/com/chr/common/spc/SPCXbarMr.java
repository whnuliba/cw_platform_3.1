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
public class SPCXbarMr {
    private double x__;
    private double mr_;
    private double x_;
    private double mr;

    public double getMr_() {
        return mr_;
    }

    public void setMr_(double mr_) {
        this.mr_ = mr_;
    }

    public double getMr() {
        return mr;
    }

    public void setMr(double mr) {
        this.mr = mr;
    }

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

    public double getX__() {
        return x__;
    }

    public void setX__(double x__) {
        this.x__ = x__;
    }

    public double getX_() {
        return x_;
    }

    public void setX_(double x_) {
        this.x_ = x_;
    }

}

