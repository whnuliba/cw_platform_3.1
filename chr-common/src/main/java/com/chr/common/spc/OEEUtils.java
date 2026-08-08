package com.chr.common.spc;

/**
 * OEEUtils
 * 2022/10/25 10:31
 * 可动率%=实际运行时间/计划运行时间
 * 运行率%=(实际产量*理想速度)/实际运行时间
 * 合格率%=(总产量-废品数)/总产量
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class OEEUtils {
    /**
     *
     * @param production 实际产量
     * @param speed 理想速度
     * @param runTime 实际运行时间
     * @return
     */
    public static double performanceRate(double production,double speed,double runTime ){
        return (production*speed)/runTime;
    }

    /**
     *
     * @param realTime 实际运行时间
     * @param planTime 计划运行时间
     * @return
     */
    public static double grainMoveRate(double realTime,double planTime){
        return realTime/planTime;
    }

    /**
     *
     * @param okNumber 合格数量
     * @param allNumber 总产量
     * @return
     */
    public static double passRate(double okNumber,double allNumber){
        return okNumber/allNumber;
    }

    /**
     *
     * @param okNumber 合格数量
     * @param allNumber 总产量
     * @param realTime 实际运行时间
     * @param planTime 计划运行时间
     * @param speed 理想节拍/速度
     * @return
     */
    public static double getOee(double okNumber,double allNumber,double realTime,double planTime,double speed){
       return performanceRate(allNumber,speed,realTime)*grainMoveRate(realTime,planTime)*passRate(okNumber,allNumber);
    }

    /**
     *
     * @param allRunTime 总的运行时间
     * @param failureFrequency 总故障次数
     * @return
     */
    public static double getMtbf(double allRunTime,int failureFrequency){
       return allRunTime/failureFrequency;
    }

    /**
     *
     * @param allRepairTime 总修复时间
     * @param failureFrequency 故障次数
     * @return
     */
    public static double getMttr(double allRepairTime,int failureFrequency){
        return allRepairTime/failureFrequency;
    }
}
