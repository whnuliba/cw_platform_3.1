package com.chr.common.spc;

import com.google.common.collect.Lists;

import java.math.BigDecimal;
import java.util.*;

/**
 * SPCUtils
 * 2022/10/24 7:59
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * mes
 * 均值控制图
 * 极差控制图
 *
 * 均值标准差控制图 均值控制  标准差控制
 * 单值-移差控制 单值控制 极差控制
 *
 */
public class SPCUtils {

    public static double [] DATA_SET_A2 = {0,1.880,1.023,0.729,0.577,0.483,0.419,0.373,0.308,0.212,0.203,0.194,0.187,0.180,0.173,0.167,0.162,0.157,0.153};
    public static double [] DATA_SET_A3 ={2.659,1.954,1.626,1.427,1.287,1.182,1.099,1.032,0.975,0.927,0.886,0.850,0.817,0.789,0.763,0.739,0.718,0.698,0.680,0.663,0.647,0.633,0.619,0.606};
    public static double [] DATA_SET_D3 ={0,0,0,0,0,0,0.076,0.136,0.184,0.223,0.363,0.378,0.391,0.403,0.415,0.425,0.434,0.443,0.451,0.459};
    public static double [] DATA_SET_D4 = {3.267,2.574,2.282,2.114,2.004,1.924,1.864,1.816,1.777,1.637,1.622,1.608,1.597,1.585,1.575,1.566,1.557,1.548,1.541};
    public static double [] DATA_SET_D2 ={1.128,1.639,2.059,2.326,2.534,2.704,2.847,2.907,3.087,3.532,3.588,3.640,3.689,3.735,3.778,3.819,3.858,0,0};
    public static double [] DATA_SET_E2 = {2.660,1.772,1.457,1.290,1.184,1.109,1.054,1.010,0.975,0.849};

    public static double [] DATA_SET_B3 = {0,0,0,0,0.030,0.118,0.185,0.239,0.284,0.321,0.354,0.382,0.406,0.428,0.448,0.466,0.482,0.497,0.510,0.523,0.534,0.545,0.555,0.565};
    public static double [] DATA_SET_B4 ={3.267,2.568,2.266,2.089,1.970,1.882,1.815,1.761,1.679,1.649,1.618,1.594,1.572,1.552,1.534,1.518,1.503,1.490,1.477,1.466,1.455,1.445,1.435};
    public static double [] DATA_SET_C4 = {0.7979,0.8862,0.9213,0.9400,0.9515,0.9594,0.9650,0.9639,0.9727,0.9754,0.9776,0.9794,0.9810,0.9823,0.9865,0.9845,0.9854,0.9862,0.9869,0.9876,0.9882,0.9887,0.9892,0.9896};

    /**
     * 均值计算
     */
    public static Double calcMean(Double ... args){
         double sum = 0;
         if(args!=null && args.length>0){
             for (int i=0;i<args.length;i++){
                 sum+=args[i];
             }
             return sum/args.length;
         }
         return null;
    }
    /**
     * 均值计算
     */
    public static Double calcMean(List<Object> args){
        double sum = 0;

        if(args!=null && args.size()>0){
            sum = args.stream().mapToDouble(c-> {
                if(c instanceof BigDecimal)
                    return ((BigDecimal) c).doubleValue();
                if(c instanceof Integer)
                    ((Integer) c).doubleValue();
                if(c instanceof Double)
                    return (double) c;
                if(c instanceof Float)
                    return ((Float) c).doubleValue();
                return 0;
            }).sum();
            return sum/args.size();
        }
        return null;
    }


    /**
     * 均值计算
     */
    public static Double calcMeanDouble(List<Double> args){
        double ave = 0;

        if(args!=null && args.size()>0){
            ave = args.stream().mapToDouble(Double::doubleValue).average().getAsDouble();
            return ave;
        }
        return null;
    }
    /**
     * 均值计算
     */
    public static Double calcMean(Integer ... args){
        double sum = 0;
        if(args!=null && args.length>0){
            for (int i=0;i<args.length;i++){
                sum+=args[i];
            }
            return sum/args.length;
        }
        return null;
    }

    public static Double calcMean(Float ... args){
        double sum = 0;
        if(args!=null && args.length>0){
            for (int i=0;i<args.length;i++){
                sum+=args[i];
            }
            return sum/args.length;
        }
        return null;
    }

    /**
     * 均值计算
     */
    public static Double calcMean(BigDecimal... args){
        double sum = 0;
        if(args!=null && args.length>0){
            for (int i=0;i<args.length;i++){
                sum+=args[i].doubleValue();
            }
            return sum/args.length;
        }
        return null;
    }
    /**
     * 极差计算
     */
    public static SPCXbar calcPoor(Double [] ... args){
        //判断极差中的数量是否相等
        //Double [][] values =Optional.ofNullable(args).orElse(new Double[1][1]);
        List<Double> rList = new ArrayList<>();
        List<Double> aList = new ArrayList<>();

        if(args !=null)
        {
            int s = 0;
            int i = 0;
            for (Double [] d:args){
                if(d ==null || d.length==0)
                    throw new RuntimeException("数据集为空");
                if(i>0){
                    if(s!=d.length)
                        throw new RuntimeException("数据集不一致");
                }
                s = d.length;
               List<Double> _val = Arrays.asList(d);
               //获取最大值
                Double max = Collections.max(_val);
                Double min = Collections.min(_val);
                rList.add(max-min);
                aList.add(calcMeanDouble(rList));
            }
            SPCXbar spcXbar = new SPCXbar();
            spcXbar.setX__(calcMeanDouble(aList));
            spcXbar.setR_(calcMeanDouble(rList));
            return spcXbar;
        }
        return null;
    }


    /**
     * 单值移动极差计算
     */
    public static SPCXbarMr calcMovePoor(List<Double>  args){
        //判断极差中的数量是否相等
        //Double [][] values =Optional.ofNullable(args).orElse(new Double[1][1]);
        List<Double> rList = new ArrayList<>();
        List<Double> aList = new ArrayList<>();

        if(args !=null)
        {
            int s = 0;
            int i = 0;
            for (int k = 0;k<args.size();k++){
                if(k>1){
                    Double mr = args.get(k)-args.get(k-1);
                    rList.add(Math.abs(mr));
                }
            }
            SPCXbarMr spcXbar = new SPCXbarMr();
            spcXbar.setX_(calcMeanDouble(args));
            spcXbar.setMr_(calcMeanDouble(rList));
            spcXbar.setSigma(CPKUtils.sigma(rList));
            spcXbar.setaList(aList);
            spcXbar.setrList(rList);
            return spcXbar;
        }
        return null;
    }

    /**
     * 移动极差计算
     */
    public static SPCXbarMr calcMovePoor(int n,List<List<Double>>  args){
        //判断极差中的数量是否相等
        List<Double> aList = new ArrayList<>();

        if(args !=null)
        {
            int s = 0;
            int i = 0;
            for (int k = 0;k<args.size();k++){
                if(args.get(k).size()<n)
                    throw new RuntimeException("选取移动极差的下标超界,不能超过样本子组的数量");
                aList.add(args.get(k).get(n-1));
            }
            return calcMovePoor(aList);
        }
        return null;
    }


    /**
     * 极差计算
     */
    public static SPCXbar calcPoor(List<List<Double>>  args){
        //判断极差中的数量是否相等
        //Double [][] values =Optional.ofNullable(args).orElse(new Double[1][1]);
        List<Double> rList = new ArrayList<>();
        List<Double> aList = new ArrayList<>();

        if(args !=null)
        {
            int s = 0;
            int i = 0;
            for (List<Double> d:args){
                if(d ==null || d.size()==0)
                    throw new RuntimeException("数据集为空");
                if(i>0){
                    if(s!=d.size())
                        throw new RuntimeException("数据集不一致");
                }
                s = d.size();
                if(s>16 || s<2)
                    throw new RuntimeException("样本集请控制在[2,16]");
                //获取最大值
                Double max = Collections.max(d);
                Double min = Collections.min(d);
                rList.add(max-min);
                aList.add(calcMeanDouble(d));
                i++;
            }
            SPCXbar spcXbar = new SPCXbar();
            spcXbar.setX__(calcMeanDouble(aList));
            spcXbar.setR_(calcMeanDouble(rList));
            //spcXbar.setSigma(CPKUtils.sigma(rList));
            spcXbar.setaList(aList);
            spcXbar.setrList(rList);
            return spcXbar;
        }
        return null;
    }

    /**
     *
     * @param args 参数 均值标准差控制
     * @return
     */
    public static SPCXbarS calcStdDev(List<List<Double>>  args){
        //判断极差中的数量是否相等
        //Double [][] values =Optional.ofNullable(args).orElse(new Double[1][1]);
        List<Double> sList = new ArrayList<>();
        List<Double> aList = new ArrayList<>();

        if(args !=null)
        {
            int s = 0;
            int i = 0;
            for (List<Double> d:args){
                if(d ==null || d.size()==0)
                    throw new RuntimeException("数据集为空");
                if(i>0 && s!=d.size())
                    throw new RuntimeException("数据集不一致");
                s = d.size();
                //获取最大值
                sList.add(CPKUtils.sigma(d));
                aList.add(calcMeanDouble(d));
                i++;
            }
            SPCXbarS spcXbar = new SPCXbarS();
            spcXbar.setX__(calcMeanDouble(aList));
            spcXbar.setS_(calcMeanDouble(sList));
            spcXbar.setaList(aList);
            spcXbar.setsList(sList);
            return spcXbar;
        }
        return null;
    }

    /**
     *
     * @param s 样本数量
     * @param tag 选取极差的下标
     * @param dataSize 需要返回的数据集
     * @param args 数据
     */
    //计算移动差
    public static void calcMoveRs(int s,int tag,int dataSize,List<Double> args){
        if(s ==0)
            s =2;
        List<List<Double>> doubleList = Lists.partition(args, s);
        SPCXbarMr spcXbar = calcMovePoor(tag,doubleList);
    }


    /**
     * X-BAR 均值极差
     * @param s 样本子组容量
     * @param args
     * @param dataSize 需要返回的数据集合大小
     * @return
     */
    public static SPC_X spcX(int s,int dataSize,List<Double> args,List<Map<String,Object>> rules){
       while (true){
           if(args.size()%s!=0){
               args.remove(0);
               continue;
           }
           break;
       }

        if(s ==0)
            s =2;
        if(s>25)
            throw new RuntimeException("选取样本集合不能大于25");
        List<List<Double>> doubleList = Lists.partition(args, s);
        SPCXbar spcXbar = calcPoor(doubleList);
        --s;
        if(spcXbar!=null)
        {
            SPC_X x = new SPC_X();

            Double dataSet = DATA_SET_A2[s];

            double cl = spcXbar.getX__();
            double lcl = spcXbar.getX__() - (dataSet*spcXbar.getR_());
            double ucl =(spcXbar.getR_()*dataSet)+spcXbar.getX__();
            x.setCl_x(cl);
            x.setUcl_x(ucl);
            x.setLcl_x(lcl);
            Double sigma =CPKUtils.StdDevEstimation(args);
            x.setSigma(sigma);
            double point = (x.getUcl_x()-x.getCl_x())/3;
            x.setU_a(x.getCl_x()+point*2);
            x.setU_b(x.getCl_x()+point);
            x.setU_c(x.getCl_x());
            x.setL_a(x.getCl_x()-point*2);
            x.setL_b(x.getCl_x()-point);
            x.setL_c(x.getCl_x());

            x.setMessage(SPCConstant.getSpcRule(x.getUcl_x(),x.getLcl_x(),x.getCl_x(),spcXbar.getaList(),rules));
            if(dataSize==0 && spcXbar.getaList().size()>100)
            {
                dataSize = 100;
                x.setDataSet(spcXbar.getaList().subList(0,dataSize));
                return x;
            }
            else if(dataSize>=spcXbar.getaList().size()){
                x.setDataSet(spcXbar.getaList().subList(0,spcXbar.getaList().size()));
                return x;
            }
            else if(dataSize<spcXbar.getaList().size()){
                x.setDataSet(spcXbar.getaList().subList(0,dataSize));
                return x;
            }

        }
         return null;
    }

    /**
     * X -BAR 极差
     * @param s 样本子组容量
     * @param args
     * @param dataSize 需要返回的数据集合大小
     * @return
     */
    public static SPC_R spcR(int s,int dataSize,List<Double> args,List<Map<String,Object>> rules){
        if(s ==0)
            s =2;
        if(s>25)
            throw new RuntimeException("选取样本集合不能大于25");
        while (true){
            if(args.size()%s!=0){
                args.remove(0);
                continue;
            }
            break;
        }
        List<List<Double>> doubleList = Lists.partition(args, s);
        --s;
        SPCXbar spcXbar = calcPoor(doubleList);
        if(spcXbar!=null)
        {
            SPC_R R = new SPC_R();

            Double dataSet_d3 = DATA_SET_D3[s];
            Double dataSet_d4 = DATA_SET_D4[s];
            double cl = spcXbar.getR_();
            double lcl = Math.max(0,dataSet_d3*spcXbar.getR_());
            double ucl = spcXbar.getR_()*dataSet_d4;
            R.setMessage(SPCConstant.getSpcRule(ucl,lcl,cl,spcXbar.getrList(),rules));
            R.setCl_r(cl);
            R.setUcl_r(ucl);
            R.setLcl_r(lcl);
            Double sigma =CPKUtils.StdDevEstimation(args);
            R.setSigma(sigma);

            double point = R.getUcl_r()-R.getCl_r();
            R.setU_a(R.getCl_r()+point*2);
            R.setU_b(R.getCl_r()+point);
            R.setU_c(R.getCl_r());
            R.setL_a(R.getCl_r()-point*2);
            R.setL_b(R.getCl_r()-point);
            R.setL_c(R.getCl_r());


            if(dataSize==0 && spcXbar.getrList().size()>100)
            {
                dataSize = 100;
                R.setDataSet(spcXbar.getrList().subList(0,dataSize));
                return R;
            }
            else if(dataSize>=spcXbar.getrList().size()){
                R.setDataSet(spcXbar.getrList().subList(0,spcXbar.getrList().size()));
                return R;
            }
            else if(dataSize<spcXbar.getrList().size()){
                R.setDataSet(spcXbar.getrList().subList(0,dataSize));
                return R;
            }

        }
        return null;
    }
    /**
     * 标准差控制
     * @param s
     * @param dataSize
     * @param args
     * @return
     */
    public static SPC_S spcS(int s,int dataSize,List<Double> args,List<Map<String,Object>> rules){
        if(s ==0)
            s =2;
        if(s>25)
            throw new RuntimeException("选取样本集合不能大于25");
        while (true){
            if(args.size()%s!=0){
                args.remove(0);
                continue;
            }
            break;
        }
        List<List<Double>> doubleList = Lists.partition(args, s);
        SPCXbarS spcXbar = calcStdDev(doubleList);
        --s;
        if(spcXbar!=null)
        {
            SPC_S x = new SPC_S();
            double cl = spcXbar.getS_();
            double lcl = Math.max(0,DATA_SET_B3[s]*spcXbar.getS_());
            double ucl =DATA_SET_B4[s]*spcXbar.getS_();
            x.setMessage(SPCConstant.getSpcRule(ucl,lcl,cl,spcXbar.getsList(),rules));
            x.setCl_s(cl);
            x.setUcl_s(ucl);
            x.setLcl_s(lcl);
            Double sigma = CPKUtils.StdDevEstimation(args);
            x.setSigma(sigma);

            if(dataSize==0 && spcXbar.getsList().size()>100)
            {
                dataSize = 100;
                x.setDataSet(spcXbar.getsList().subList(0,dataSize));
                return x;
            }
            else if(dataSize>=spcXbar.getsList().size()){
                x.setDataSet(spcXbar.getsList().subList(0,spcXbar.getsList().size()));
                return x;
            }
            else if(dataSize<spcXbar.getsList().size()){
                x.setDataSet(spcXbar.getsList().subList(0,dataSize));
                return x;
            }

        }
        return null;
    }

    /**
     * 均值标准差控制
     * @param s
     * @param dataSize
     * @param args
     * @return
     */
    public static SPC_X spcXS(int s,int dataSize,List<Double> args,List<Map<String,Object>> rules){
        if(s ==0)
            s =2;
        if(s>25)
            throw new RuntimeException("选取样本集合不能大于25");
        while (true){
            if(args.size()%s!=0){
                args.remove(0);
                continue;
            }
            break;
        }
        List<List<Double>> doubleList = Lists.partition(args, s);
        SPCXbarS spcXbar = calcStdDev(doubleList);
        --s;
        if(spcXbar!=null)
        {
            SPC_X x = new SPC_X();

            Double dataSet = DATA_SET_A3[s];
            double cl = spcXbar.getX__();
            double lcl = spcXbar.getX__() - (dataSet*spcXbar.getS_());
            double ucl =(spcXbar.getS_()*dataSet)+spcXbar.getX__();
            x.setMessage(SPCConstant.getSpcRule(ucl,lcl,cl,spcXbar.getaList(),rules));
            x.setCl_x(cl);
            x.setUcl_x(ucl);
            x.setLcl_x(lcl);
            Double sigma = CPKUtils.StdDevEstimation(args);
            x.setSigma(sigma);
            x.setU_a(3*sigma+spcXbar.getX__());
            x.setU_b(2*sigma+spcXbar.getX__());
            x.setU_c(sigma+spcXbar.getX__());
            x.setL_a(spcXbar.getX__()-(3*sigma));
            x.setL_b(spcXbar.getX__()-(2*sigma));
            x.setL_c(spcXbar.getX__()-sigma);

            if(dataSize==0 && spcXbar.getaList().size()>100)
            {
                dataSize = 100;
                x.setDataSet(spcXbar.getaList().subList(0,dataSize));
                return x;
            }
            else if(dataSize>=spcXbar.getaList().size()){
                x.setDataSet(spcXbar.getaList().subList(0,spcXbar.getsList().size()));
                return x;
            }
            else if(dataSize<spcXbar.getaList().size()){
                x.setDataSet(spcXbar.getaList().subList(0,dataSize));
                return x;
            }

        }
        return null;
    }

    /**
     * 根据已经给给定的上下限计算点位图,极差
     * @param ucl
     * @param lcl
     * @param cl
     * @param s
     * @param dataSize
     * @param args
     * @return
     */
    public static SPC_R judgeR(double ucl,double lcl,double cl,int s,int dataSize,List<Double> args,List<Map<String,Object>> rules){

        if(s ==0)
            s =2;
        while (true){
            if(args.size()%s!=0){
                args.remove(0);
                continue;
            }
            break;
        }
        List<List<Double>> doubleList = Lists.partition(args, s);
        --s;
        SPCXbar spcXbar = calcPoor(doubleList);
        if(spcXbar!=null)
        {
            SPC_R R = new SPC_R();
            R.setCl_r(cl);
            R.setUcl_r(ucl);
            R.setLcl_r(lcl);
            Double sigma =CPKUtils.StdDevEstimation(args);
            R.setSigma(sigma);

            double point = (R.getUcl_r()-R.getCl_r())/3;
            R.setU_a(R.getCl_r()+point*2);
            R.setU_b(R.getCl_r()+point);
            R.setU_c(R.getCl_r());
            R.setL_a(R.getCl_r()-point*2);
            R.setL_b(R.getCl_r()-point);
            R.setL_c(R.getCl_r());

            R.setMessage(SPCConstant.getSpcRule(R.getUcl_r(),R.getLcl_r(),R.getCl_r(),spcXbar.getrList(),rules));
            if(dataSize==0 && spcXbar.getrList().size()>100)
            {
                dataSize = 100;
                R.setDataSet(spcXbar.getrList().subList(0,dataSize));
                return R;
            }
            else if(dataSize>=spcXbar.getrList().size()){
                R.setDataSet(spcXbar.getrList().subList(0,spcXbar.getrList().size()));
                return R;
            }
            else if(dataSize<spcXbar.getrList().size()){
                R.setDataSet(spcXbar.getrList().subList(0,dataSize));
                return R;
            }
        }
        return null;
    }


    /**
     * 根据已经给给定的上下限计算点位图,平均值图
     * @param ucl
     * @param lcl
     * @param cl
     * @param s
     * @param dataSize
     * @param args
     * @return
     */
    public static SPC_X judgeX(double ucl,double lcl,double cl,int s,int dataSize,List<Double> args,List<Map<String,Object>> rules){

        if(s ==0)
            s =1;
        while (true){
            if(args.size()%s!=0){
                args.remove(0);
                continue;
            }
            break;
        }
        List<List<Double>> doubleList = Lists.partition(args, s);
        SPCXbarS spcXbar = calcStdDev(doubleList);
        --s;
        SPC_X x = new SPC_X();
        if(spcXbar!=null)
        {

            x.setCl_x(cl);
            x.setUcl_x(ucl);
            x.setLcl_x(lcl);
            Double sigma = CPKUtils.StdDevEstimation(args);
            x.setSigma(sigma);
            double point = (ucl-cl)/3;
            x.setU_a(cl+point*2);
            x.setU_b(cl+point);
            x.setU_c(cl);
            x.setL_a(cl-point*2);
            x.setL_b(cl-point);
            x.setL_c(cl);
            if(dataSize==0 && spcXbar.getsList().size()>100)
            {
                dataSize = 100;
                x.setDataSet(spcXbar.getaList().subList(0,dataSize));
            }
            else if(dataSize>=spcXbar.getsList().size()){
                x.setDataSet(spcXbar.getaList().subList(0,spcXbar.getsList().size()));
            }
            else if(dataSize<spcXbar.getsList().size()){
                x.setDataSet(spcXbar.getaList().subList(0,dataSize));
            }

            x.setMessage(SPCConstant.getSpcRule(ucl,lcl,cl,spcXbar.getaList(),rules));

        }
        return x;
    }


    /**
     * 根据已经给给定的上下限计算点位图，标准差图
     * @param ucl
     * @param lcl
     * @param cl
     * @param s
     * @param dataSize
     * @param args
     * @return
     */
    public static SPC_S judgeS(double ucl,double lcl,double cl,int s,int dataSize,List<Double> args,List<Map<String,Object>> rules){

        if(s ==0)
            s =1;
        while (true){
            if(args.size()%s!=0){
                args.remove(0);
                continue;
            }
            break;
        }
        List<List<Double>> doubleList = Lists.partition(args, s);
        SPCXbarS spcXbar = calcStdDev(doubleList);
        --s;
        SPC_S x = new SPC_S();
        if(spcXbar!=null)
        {
            x.setCl_s(cl);
            x.setUcl_s(ucl);
            x.setLcl_s(lcl);
            Double sigma = CPKUtils.StdDevEstimation(args);
            x.setSigma(sigma);
            double point = (ucl-cl)/3;
            x.setU_a(cl+point*2);
            x.setU_b(cl+point);
            x.setU_c(cl);
            x.setL_a(cl-point*2);
            x.setL_b(cl-point);
            x.setL_c(cl);
            if(dataSize==0 && spcXbar.getsList().size()>100)
            {
                dataSize = 100;
                x.setDataSet(spcXbar.getsList().subList(0,dataSize));
            }
            else if(dataSize>=spcXbar.getsList().size()){
                x.setDataSet(spcXbar.getsList().subList(0,spcXbar.getsList().size()));
            }
            else if(dataSize<spcXbar.getsList().size()){
                x.setDataSet(spcXbar.getsList().subList(0,dataSize));
            }
          x.setMessage(SPCConstant.getSpcRule(ucl,lcl,cl,spcXbar.getsList(),rules));
        }
        return x;
    }

}
