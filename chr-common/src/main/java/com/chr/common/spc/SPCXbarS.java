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
public class SPCXbarS {
    private double x__;
    private double s_;
    private double x_;
    private double s;
    //极差集合
    private List<Double> sList;
    //极差均值集合
    private List<Double> aList;

    private Double sigma;

    public List<Double> getsList() {
        return sList;
    }

    public void setsList(List<Double> sList) {
        this.sList = sList;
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

    public double getS_() {
        return s_;
    }

    public void setS_(double s_) {
        this.s_ = s_;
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

