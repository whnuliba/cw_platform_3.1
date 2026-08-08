package com.chr.multds.dynamic;

import com.alibaba.druid.pool.DruidDataSource;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertyName;
import org.springframework.boot.context.properties.source.ConfigurationPropertyNameAliases;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

/**
 * @Class ExtDynamicDataSourceRegister
 * @author: wanghao
 * @Date:2022/3/29 8:06
 * @Version 1.0
 */
@Component
public class ExtDynamicDataSourceRegister implements ExtDataSource {
    private final static ConfigurationPropertyNameAliases aliases = new ConfigurationPropertyNameAliases();

    /**
     * 由于部分数据源配置不同，所以在此处添加别名，避免切换数据源出现某些参数无法注入的情况
     */
    static {
        aliases.addAliases("url", new String[]{"jdbc-url"});
        aliases.addAliases("username", new String[]{"user"});
    }
    @Autowired
    private DynamicRoutingDataSource dynamicRoutingDataSource;
    @Override
    public void addDataSource(List<Map> config) {
       if(config.size()==0)
           return;
       for(int i=0;i<config.size();i++){
           Map map = config.get(i);
           if(!map.containsKey("key") || map.get("key")==null )
               continue;
           if(!map.containsKey("password") || map.get("password")==null )
               continue;
           if(!map.containsKey("url") || map.get("url")==null )
               continue;
           if(!map.containsKey("type") || map.get("type")==null )
               continue;
           if(!map.containsKey("username") || map.get("username")==null )
               continue;
           if(!map.containsKey("driver-class-name") || map.get("driver-class-name")==null )
               continue;
           if(!map.get("type").equals("com.alibaba.druid.pool.DruidDataSource"))
               continue;
           Class<? extends DataSource> clazz = getDataSourceType(map.get("type").toString());
           Object key = map.get("key");
           Map sysDs =dynamicRoutingDataSource.getResolvedDataSources();
           if(sysDs!=null && sysDs.containsKey(key))
               continue;
           Map<Object, DataSource> ds = dynamicRoutingDataSource.getExtDataSource();
           if(ds.containsKey(key))
               continue;
           DataSource dataSource = bind(clazz, map);
           ds.put(key,dataSource);
       }
    }

    @Override
    public void removeDataSource(String key) {
        Map<Object, DataSource> ds = dynamicRoutingDataSource.getExtDataSource();
        if(!ds.containsKey(key))
            return;
        DruidDataSource dataSource = (DruidDataSource) ds.remove(key);
        dataSource.close();
    }

    public  <T extends DataSource> T bind(Class<T> clazz, Map properties) {
        ConfigurationPropertySource source = new MapConfigurationPropertySource(properties);
        Binder binder = new Binder(new ConfigurationPropertySource[]{source.withAliases(aliases)});
        // 通过类型绑定参数并获得实例对象
        return binder.bind(ConfigurationPropertyName.EMPTY, Bindable.of(clazz)).get();
    }

    public Class<? extends DataSource> getDataSourceType(String typeStr) {
        Class<? extends DataSource> type;
        try {
            if (StringUtils.hasLength(typeStr)) {
                // 字符串不为空则通过反射获取class对象
                type = (Class<? extends DataSource>) Class.forName(typeStr);
            } else {
                // 默认为hikariCP数据源，与springboot默认数据源保持一致
                type = HikariDataSource.class;
            }
            return type;
        } catch (Exception e) {
            throw new IllegalArgumentException("can not resolve class with type: " + typeStr); //无法通过反射获取class对象的情况则抛出异常，该情况一般是写错了，所以此次抛出一个runtimeexception
        }
    }

}
