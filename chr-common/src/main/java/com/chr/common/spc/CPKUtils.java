package com.chr.common.spc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * CPKUtils
 * 2022/10/24 10:21
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class CPKUtils {

    public final static double NOTVALID=-99999;
    /**
     * 西格玛计算
     * @param args 数据集
     * @return
     */
    public static Double sigma(List<Double> args){
        //求平均值
       Double avgValue= calcMean(args);
       if(avgValue==null)
           throw new RuntimeException("数据集为空");
       double variance = 0;//方差
       for (Double d : args){
           variance +=(d-avgValue)*(d-avgValue);
       }
       double sm = Math.sqrt((variance)/(args.size()-1));
       return sm;
    }

    /**
     * 西格玛计算
     * @param args 数据集
     * @return
     */
    public static Double sigma(Double... args){
        //求平均值
        Double avgValue=calcMean(Arrays.asList(args));
        if(avgValue==null)
            throw new RuntimeException("数据集为空");
        double variance = 0;//方差
        for (Double d : args){
            variance +=(d-avgValue)*(d-avgValue);
        }
        double sm = Math.sqrt((variance)/(args.length-1));
        return sm;
    }

    /**
     *
     * @param usl 规格上线
     * @param lsl 规格下线
     * @param args 数据集
     * @return
     */
    public static Double cp(double usl,double lsl,List<Double> args){
       return (usl-lsl)/(6*StdDevEstimation(args));
    }

    /**
     * 偏移系数
     * @param usl 规格上线
     * @param lsl 规格下线
     * @param args 数据集
     * @return
     */
    public static Double k(double usl,double lsl,List<Double> args){
        if(usl==lsl)
            throw new RuntimeException("规格上下限不能相等");
        double M = (usl+lsl)/2;
        Double avgValue= calcMean(args);
        double kValue = (2*Math.abs(M-avgValue))/(usl-lsl);
        return kValue;
    }

    /**
     * 采用6西格玛  6σ
     * @param usl 规格上线
     * @param lsl 规格下线
     * @param args 数据集
     * @return 返回cpk
     */
    public static Double getCpk(double usl,double lsl,List<Double> args){
        return (1-k(usl,lsl,args))*cp(usl,lsl,args);
    }



    /**
     *
     * @param usl 规格上线
     * @param lsl 规格下线
     * @param args 数据集
     * @return
     */
    public static Double cpu(double usl,double lsl,List<Double> args){
        return (usl-calcMean(args))/(3*StdDevEstimation(args));
    }


    /**
     * 有子组的CPU计算
     * @param usl 规格上线
     * @param lsl 规格下线
     * @param args 数据集
     * @return
     */
    public static Double sub_cpu(double usl,double lsl,List<List<Double>> args){
        List<Double> aList = new ArrayList<>();
        for (int i=0;i<args.size();i++){
            aList.add(calcMean(args.get(i)));
        }
        Double x__ = calcMean(aList);
        return (usl-x__)/(3*sub_StdDevEstimation(args));
    }

    /**
     *
     * @param usl 规格上线
     * @param lsl 规格下线
     * @param args 数据集
     * @return
     */
    public static Double cpl(double usl,double lsl,List<Double> args){
        return (calcMean(args)-lsl)/(3*StdDevEstimation(args));
    }

    /**
     * 有子组的CPL计算
     * @param usl 规格上线
     * @param lsl 规格下线
     * @param args 数据集
     * @return
     */
    public static Double sub_cpl(double usl,double lsl,List<List<Double>> args){
        List<Double> aList = new ArrayList<>();
        for (int i=0;i<args.size();i++){
            aList.add(calcMean(args.get(i)));
        }
        Double x__ = calcMean(aList);
        return (x__-lsl)/(3*sub_StdDevEstimation(args));
    }

    /**
     * 采用3西格玛  3σ 计算的结果和6σ一样
     * @param usl 规格上线
     * @param lsl 规格下线
     * @param args 数据集
     * @return 返回cpk
     */
    public static Double getCpk3(double usl,double lsl,List<Double> args){
        return Math.min(cpu(usl,lsl,args),cpl(usl,lsl,args));
    }

    /**
     * 均值计算
     */
    public static Double calcMean(List<Double> args){
        double sum = 0;

        if(args!=null && args.size()>0){
            sum = args.stream().mapToDouble(c-> {
                return c;
            }).sum();
            return sum/args.size();
        }
        return null;
    }
    /**
     * 子组样本容量标准差估计
     * @param args
     * @return
     */
    public static Double sub_StdDevEstimation(List<List<Double>> args){
        //获取C4
        double c4 = 0;
        int n = args.get(0).size();
        List<Double> stdDevList = new ArrayList<>();
        for (int i=0;i<args.size();i++){
            if(n!=args.get(i).size())
                throw new RuntimeException("子组样本容量不一致");
            stdDevList.add(sigma(args.get(i)));
        }
        if(n<=25)
            c4 = SPCConstant.DATA_SET_C4[n-1];
        else{
            c4 = 4*(n-1)/(4*n-3);
        }
        double s_ = calcMean(stdDevList);
        return s_/c4;
    }

    /**
     * 样本容量标准差估计
     * @param args
     * @return
     */
    public static Double StdDevEstimation(List<Double> args){
        //获取C4
        int n = args.size()-1;
        double s_ = sigma(args);
        return s_/SPCConstant.C4(n);
    }


    /**
     * 机械能力指数
     * @param args
     * @return
     */
    public static Double sub_Cmk(double usl,double lsl,List<List<Double>> args){
        return (usl-lsl)/(8*sub_StdDevEstimation(args));
    }

    /**
     * 机械能力指数
     * @param args
     * @return
     */
    public static Double Cmk(double usl,double lsl,List<Double> args){
        return (usl-lsl)/(8*StdDevEstimation(args));
    }

    /**
     * 过程能力比值
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double sub_CR(double usl,double lsl,List<List<Double>> args){
        return (6*sub_StdDevEstimation(args))/(usl-lsl);
    }

    /**
     * 过程能力比值
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double CR(double usl,double lsl,List<Double> args){
        return (6*StdDevEstimation(args))/(usl-lsl);
    }

    /**
     * 过程性能指数
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double PP(double usl,double lsl,List<Double> args){
        return (usl-lsl)/(6*sigma(args));
    }

    /**
     * 过程性能比值
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double PR(double usl,double lsl,List<Double> args){
        return 1/PP(usl,lsl,args);
    }

    /**
     * 上线过程性能指数
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double PPU(double usl,double lsl,List<Double> args){
        return (usl-calcMean(args))/(3*sigma(args));
    }

    /**
     * 下限过程性能指数
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double PPL(double usl,double lsl,List<Double> args){
        return (calcMean(args)-usl)/(3*sigma(args));
    }

    /**
     * 修正过程能力指数
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double PPK(double usl,double lsl,List<Double> args){
        return Math.min(PPL(usl,lsl,args),PPU(usl,lsl,args));
    }

    /**
     * 目标能力指数
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double CPM(double usl,double lsl,List<Double> args){
        double T = usl-lsl;
        return T/(6*Math.sqrt((StdDevEstimation(args)*StdDevEstimation(args))+((calcMean(args)-T)*(calcMean(args)-T))));
    }


    /**
     * 目标能力指数
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double CPMbySigma_cpm(double usl,double lsl,List<Double> args){
        double T = usl-lsl;
        return T/(6*sigma_cpm(usl,lsl,args));
    }

    /**
     * 目标能力指数的西格玛
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double sigma_cpm(double usl,double lsl,List<Double> args){
        double T = usl-lsl;
        double s_sum = 0;
        for (int i=0;i<args.size();i++){
            s_sum+=((args.get(i)-T)*(args.get(i)-T));
        }
        return Math.sqrt(s_sum/(args.size()-1));
    }

    /**
     * 目标过程性能指数
     * @param usl
     * @param lsl
     * @param args
     * @return
     */
    public static Double PPM(double usl,double lsl,List<Double> args){
        double T = usl-lsl;
        return T/(6*Math.sqrt((sigma(args)*sigma(args))+((calcMean(args)-T)*(calcMean(args)-T))));

    }
}
