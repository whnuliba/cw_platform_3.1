package com.chr.multds.dynamic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Class LoadDataSourceConfigure
 * @author: wanghao
 * @Date:2022/3/29 13:31
 * @Version 1.0
 */
@Component
public class LoadDataSourceConfigure implements LoadDataSource{
    @Autowired
    private ExtDataSource extDataSource;
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Override
    public void loadYaml(String src) {
        final List<String> currRegDs = new ArrayList<>();
        if(src==null || "".equals(src.trim())){
            Map<Object, DataSource> map= dynamicRoutingDataSource.getExtDataSource();
            if(map==null || map.size()==0)
                return;
            dynamicRoutingDataSource.getExtDataSource().forEach((k,v)->{
                currRegDs.add(k.toString());
            });
            currRegDs.forEach(c->{
                extDataSource.removeDataSource(c);
            });
            return;
        }
        Yaml yaml = new Yaml();
        List<Map> configs = yaml.load(src);
        //解析获取到key
        final List<String> keys = new ArrayList<>();
        configs.forEach(item->{
            if(item.containsKey("key") && item.get("key")!=null)
                keys.add(item.get("key").toString());
        });
        dynamicRoutingDataSource.getExtDataSource().forEach((k,v)->{
            currRegDs.add(k.toString());
        });
        currRegDs.forEach(c->{
            if(!keys.contains(c))
            {
                extDataSource.removeDataSource(c);
            }
        });
        extDataSource.addDataSource(configs);
    }
}
