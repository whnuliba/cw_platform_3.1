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
public class SPCXbar {
    private double x__;
    private double r_;
    private double x_;
    private double r;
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

    public double getR_() {
        return r_;
    }

    public void setR_(double r_) {
        this.r_ = r_;
    }

    public double getX_() {
        return x_;
    }

    public void setX_(double x_) {
        this.x_ = x_;
    }

    public double getR() {
        return r;
    }

    public void setR(double r) {
        this.r = r;
    }
}

