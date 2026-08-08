package com.chr.schedule;

/**
 * @Class Constant
 * @author: wanghao
 * @Date:2022/3/10 12:44
 * @Version 1.0
 */
public interface Constant {

    public enum ParamTypes{
        REF(1,"引用格式@{xxx}"),
        CONCAT(0,"拼接形式#{where}")
        ;
        int value;
        String name;
        ParamTypes(int value,String name){
            this.name=name;
            this.value=value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }


    public enum DsTypes{
        CONN(1,"使用连接JDBC"),
        POOL(2,"使用连接池"),
        INFLUXDB_V1(3,"influxDB_V1"),
        INFLUXDB_V2(4,"influxDB_V2"),
        MONGO(5,"MONGO"),
        ;
        int value;
        String name;
        DsTypes(int value,String name){
            this.name=name;
            this.value=value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }

}
