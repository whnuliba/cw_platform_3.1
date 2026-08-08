package com.chr.common.spc;

import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CPKConstant
 * 2022/10/26 11:15
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class SPCConstant {
    public static double [] DATA_SET_A2 = {0,1.880,1.023,0.729,0.577,0.483,0.419,0.373,0.308,0.212,0.203,0.194,0.187,0.180,0.173,0.167,0.162,0.157,0.153};
    public static double [] DATA_SET_A3 ={2.659,1.954,1.626,1.427,1.287,1.182,1.099,1.032,0.975,0.927,0.886,0.850,0.817,0.789,0.763,0.739,0.718,0.698,0.680,0.663,0.647,0.633,0.619,0.606};
    public static double [] DATA_SET_D3 ={0,0,0,0,0,0,0.076,0.136,0.184,0.223,0.363,0.378,0.391,0.403,0.415,0.425,0.434,0.443,0.451,0.459};
    public static double [] DATA_SET_D4 = {3.267,2.574,2.282,2.114,2.004,1.924,1.864,1.816,1.777,1.637,1.622,1.608,1.597,1.585,1.575,1.566,1.557,1.548,1.541};
    public static double [] DATA_SET_D2 ={1.128,1.639,2.059,2.326,2.534,2.704,2.847,2.907,3.087,3.532,3.588,3.640,3.689,3.735,3.778,3.819,3.858,0,0};
    public static double [] DATA_SET_E2 = {2.660,1.772,1.457,1.290,1.184,1.109,1.054,1.010,0.975,0.849};

    public static double [] DATA_SET_B3 = {0,0,0,0,0.030,0.118,0.185,0.239,0.284,0.321,0.354,0.382,0.406,0.428,0.448,0.466,0.482,0.497,0.510,0.523,0.534,0.545,0.555,0.565};
    public static double [] DATA_SET_B4 ={3.267,2.568,2.266,2.089,1.970,1.882,1.815,1.761,1.679,1.649,1.618,1.594,1.572,1.552,1.534,1.518,1.503,1.490,1.477,1.466,1.455,1.445,1.435};
    public static double [] DATA_SET_C4 = {0.7979,0.8862,0.9213,0.9400,0.9515,0.9594,0.9650,0.9639,0.9727,0.9754,0.9776,0.9794,0.9810,0.9823,0.9865,0.9845,0.9854,0.9862,0.9869,0.9876,0.9882,0.9887,0.9892,0.9896};
    public static double C4(int n){
        if(n<=25)
            return SPCConstant.DATA_SET_C4[n-1];
        else{
            return  4*((double)n-1)/(4*(double)n-3);
        }
    }
    /**
     * 1个点落在A区以外
     */
    public final static  String SPC_RULE_1 = "RULE_1";
    /**
     * 连续9个点落在中心线的同一侧
     */
    public final static  String SPC_RULE_2 = "RULE_2";
    /**
     * 连续6个点递增或递减
     */
    public final static  String SPC_RULE_3 = "RULE_3";
    /**
     * 连续14个点中相邻点交替上下
     */
    public final static  String SPC_RULE_4 = "RULE_4";
    /**
     * 连续3个点中有2个点落在中心线同一侧的B区以外
     */
    public final static  String SPC_RULE_5 = "RULE_5";
    /**
     * 连续5个点中有4个点落在中心线同一侧的C区以外
     */
    public final static  String SPC_RULE_6 = "RULE_6";
    /**
     * 连续15个点落在中心线两侧的C区以内
     */
    public final static  String SPC_RULE_7 = "RULE_7";
    /**
     * 连续8个点落在中心线两侧且无一在C区内
     */
    public final static  String SPC_RULE_8 = "RULE_8";


    public final static String AREA_AX = "AX";
    public final static String AREA_A = "A";
    public final static String AREA_B = "B";
    public final static String AREA_C = "C";

    public final static Map<String,String> SPC_RULE = new LinkedHashMap<>();


    static {
        SPC_RULE.put(SPC_RULE_1,"至少1个点落在A区以外");
        SPC_RULE.put(SPC_RULE_2,"至少连续9个点落在中心线的同一侧");
        SPC_RULE.put(SPC_RULE_3,"至少连续6个点递增或递减");
        SPC_RULE.put(SPC_RULE_4,"至少连续14个点中相邻点交替上下");
        SPC_RULE.put(SPC_RULE_5,"至少连续3个点中有2个点落在中心线同一侧的B区以外");
        SPC_RULE.put(SPC_RULE_6,"至少连续5个点中有4个点落在中心线同一侧的C区以外");
        SPC_RULE.put(SPC_RULE_7,"至少连续15个点落在中心线两侧的C区以内");
        SPC_RULE.put(SPC_RULE_8,"至少连续8个点落在中心线两侧且无一在C区内");
    }
    /**
     * @param ucl
     * @param lcl
     * @param cl
     * @param data
     * @return
     */
    public static Map<String, String> getSpcRule(double ucl, double lcl, double cl , List<Double> data,List<Map<String,Object>> rules){
        double areaSize =Math.abs(ucl-cl);
        Map<String,String> map = new HashMap<>();
        List<String> ax = new ArrayList<>();
        int ja=0;
        int jb=0;
        int inca = 0;
        int incb = 1;
        int i15 = 0;
        int i8=0;
        int i14 =0;
        Map<String,Boolean> enable = new LinkedHashMap<>();
        if(rules!=null && rules.size()>0){

            rules.forEach(c->{
                 if(c.containsKey("rule") && c.containsKey("enable")){
                     Object en = c.get("enable");
                     if(en !=null && en instanceof Boolean)
                         enable.put((String) c.get("rule"), (Boolean) en);
                     else   enable.put((String) c.get("rule"), false);
                 }

            });
        }

        for (int i=0;i<data.size();i++){
             if(AREA_AX.equals(area(areaSize,cl,data.get(i)))){
                 ax.add(i+"");
             }
            if(data.get(i)-cl>0){
                ja++;
            }else {
                ja=0;
            }
             if(data.get(i)-cl<=0){
                 jb++;
             }else {
                 jb=0;
             }

            if(ja>=9 || jb>=9)
            {

                if(enable.containsKey(SPC_RULE_2) && enable.get(SPC_RULE_2)!=null && enable.get(SPC_RULE_2))
                    map.put(SPC_RULE_2,MessageFormat.format("{0};{1}个点",SPC_RULE.get(SPC_RULE_2),ja>jb?ja:jb)); //连续9个点在中心线同一侧
            }

            if(i<data.size()-2){
                int div = Double.compare(data.get(i),data.get(i+1))+Double.compare(data.get(i+1),data.get(i+2));
                if(i<data.size()-2 && div==0){
                    i14++;
                }else
                    i14=0;
                if(i14>=12){ //两个比值之和一定为0
                    if(enable.containsKey(SPC_RULE_4) && enable.get(SPC_RULE_4)!=null && enable.get(SPC_RULE_4))
                        map.put(SPC_RULE_4,MessageFormat.format("{0};{1}",SPC_RULE.get(SPC_RULE_4),i));
                }
            }
             if(i>0 && data.get(i)>data.get(i-1)){
                 inca ++;
             }else
                 inca=0;

             if(i>0 && data.get(i)<data.get(i-1)){
                 incb ++;
             }else
                 incb=0;

             if(inca>=6 || incb>=6)
             {
                 String msg = SPC_RULE.get(SPC_RULE_3);
                 if(inca>=6)
                     msg +=MessageFormat.format(";{0}个点递增",inca);
                 if(incb>=6)
                     msg +=MessageFormat.format(";{0}个点递减",incb);
                 if(enable.containsKey(SPC_RULE_3) && enable.get(SPC_RULE_3)!=null && enable.get(SPC_RULE_3))
                     map.put(SPC_RULE_3,msg); //连续9个点在中心线同一侧
             }

            //连续3个点
            if(i>2){
                int _a = 0;
                if((data.get(i)>cl && data.get(i-1)>cl && data.get(i-2)>cl)
                  || (data.get(i)<cl && data.get(i-1)<cl && data.get(i-2)<cl)){
                    _a+=area(areaSize,cl,data.get(i)).equals(AREA_A)?1:0;
                    _a+=area(areaSize,cl,data.get(i-1)).equals(AREA_A)?1:0;
                    _a+=area(areaSize,cl,data.get(i-2)).equals(AREA_A)?1:0;
                    if(_a>=2){
                        if(enable.containsKey(SPC_RULE_5) && enable.get(SPC_RULE_5)!=null && enable.get(SPC_RULE_5))
                            map.put(SPC_RULE_5,MessageFormat.format("{0}",SPC_RULE.get(SPC_RULE_5)));
                    }
                }
            }

            //连续3个点
            if(i>4){
                int _a = 0;
                if((data.get(i)>cl && data.get(i-1)>cl && data.get(i-2)>cl && data.get(i-3)>cl && data.get(i-4)>cl)
                        || (data.get(i)<cl && data.get(i-1)<cl && data.get(i-2)<cl && data.get(i-3)<cl && data.get(i-4)<cl)) {
                    _a += area(areaSize, cl, data.get(i)).equals(AREA_B) ? 1 : 0;
                    _a += area(areaSize, cl, data.get(i - 1)).equals(AREA_B) ? 1 : 0;
                    _a += area(areaSize, cl, data.get(i - 2)).equals(AREA_B) ? 1 : 0;
                    _a += area(areaSize, cl, data.get(i - 3)).equals(AREA_B) ? 1 : 0;
                    _a += area(areaSize, cl, data.get(i - 4)).equals(AREA_B) ? 1 : 0;
                    if (_a >= 4) {
                        if(enable.containsKey(SPC_RULE_6) && enable.get(SPC_RULE_6)!=null && enable.get(SPC_RULE_6))
                            map.put(SPC_RULE_6, MessageFormat.format("{0}",SPC_RULE.get(SPC_RULE_6)));
                    }
                }
            }

            //15个点
             if(AREA_C.equals(area(areaSize, cl, data.get(i)))){
                 i15++;
             }else
                 i15=0;
             if(i15>=15){
                 if(enable.containsKey(SPC_RULE_7) && enable.get(SPC_RULE_7)!=null && enable.get(SPC_RULE_7))
                     map.put(SPC_RULE_7,MessageFormat.format("{0};{1}个点",SPC_RULE.get(SPC_RULE_7),i15));
             }

            if(AREA_B.equals(area(areaSize, cl, data.get(i)))){
                i8++;
            }else
                i8=0;
            if(i8>=8){
                if(enable.containsKey(SPC_RULE_8) && enable.get(SPC_RULE_8)!=null && enable.get(SPC_RULE_8))
                    map.put(SPC_RULE_8,MessageFormat.format("{0};{1}个点",SPC_RULE.get(SPC_RULE_8),i8));
            }
         }
        if(ax.size()>0){
            if(enable.containsKey(SPC_RULE_1) && enable.get(SPC_RULE_1)!=null && enable.get(SPC_RULE_1))
                map.put(SPC_RULE_1, MessageFormat.format("{0};{1}个点:[{2}]",SPC_RULE.get(SPC_RULE_1),ax.size(),String.join(",",ax)));
        }
        return map;
    }

    public static String area(double ucl, double lcl,double cl,Double point){
        return area(ucl-cl,cl,point);
    }

    public static String area(double areaSize,double cl,Double point){
        double pointSize =Math.abs(point-cl);
        double cPoint = areaSize/3;
        if(pointSize>cPoint*3)
            return AREA_AX;
        else if(pointSize>cPoint*2)
            return AREA_A;
        else if(pointSize>cPoint)
            return AREA_B;
        else if(pointSize>0)
            return AREA_C;
        return "#";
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
     * 计算一组数据集的正太分布曲线
     * @param data 采样的点
     * @return gaussian计算后的值
     */
    public static Map<String,Object>  gaussian(List<Double> data){
        Double sigma = sigma(data);
        Double mean = calcMean(data);
        List<Double> fxList = new ArrayList<>();
        data.forEach(c->{
            double fx = (Math.sqrt(2 * Math.PI) * sigma) * Math.pow(Math.E, (-(Math.pow(c- mean, 2) / (2 * Math.pow(sigma, 2)))));
            //double fx = (1/(Math.sqrt(2*Math.PI)*sigma))*Math.exp(-(((c-mean)*(c-mean))/(2*sigma*sigma)));
            fxList.add(fx);
        });
       Map<String,Object> map = new LinkedHashMap<>();
        map.put("mean",mean);
        map.put("sigma",sigma);
        map.put("gaussian",fxList);
        map.put("data",data);
        return map;
    }
}
