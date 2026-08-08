package com.chr.mongodb;

import com.chr.common.StringUtil;
import com.chr.common.utils.LogUtils;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.boot.autoconfigure.mongo.MongoProperties;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertyName;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.yaml.snakeyaml.Yaml;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @description: some desc
 * @className CustomRedisFactory
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/2 20:26
 */
public class CustomMongodbFactory {
    private final static Map<String, MongoClient> mongoPool = new LinkedHashMap<>();
    private final static Map<String, MongoTemplate> mongoTemplateMap = new LinkedHashMap<>();

    public static void loadYaml(String src) {
        final List<String> currRegDs = new ArrayList<>();
        if(src==null || "".equals(src.trim())){
            mongoPool.forEach((k,v)->{
                currRegDs.add(k);
            });
            if(currRegDs.size()==0)
                return;
            currRegDs.forEach(c->{
                removeMongodbDataSource(c);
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
        mongoPool.forEach((k,v)->{
            currRegDs.add(k);
        });
        currRegDs.forEach(c->{
            if(!keys.contains(c))
            {
                removeMongodbDataSource(c);
            }
        });
        addMongodbDataSource(configs);

    }

    private static void addMongodbDataSource(List<Map> configs){
        for (Map map :configs){
            if(!map.containsKey("key") || map.get("key")==null ||!StringUtil.isNoneEmpty(map.get("key").toString()))
                return;
            if(mongoPool.containsKey(map.get("key")))
                continue;
            if(map.containsKey("mongo") && map.get("mongo")!=null && ((Map)map.get("mongo")).size()>0){
                  MongoProperties mongoProperties = bind(MongoProperties.class, (Map) map.get("mongo"));
                  try  {
                      MongoClient mongoClient = MongoClients.create(mongoProperties.getUri());
                      mongoPool.put(map.get("key").toString(),mongoClient);
                      MongoDatabaseFactory mongoDatabaseFactory = new SimpleMongoClientDatabaseFactory(mongoClient,mongoProperties.getMongoClientDatabase());
                      MongoTemplate mongoTemplate = new MongoTemplate(mongoDatabaseFactory);
                      mongoTemplateMap.put(map.get("key").toString(),mongoTemplate);

                }catch (Exception ex){
                  LogUtils.getInstance(CustomMongodbFactory.class).error("解析mongodb连接源错误");
                }
            }
        }
    }
    private static void removeMongodbDataSource(String key){
        if(mongoPool.containsKey(key)){
            MongoClient pool = mongoPool.remove(key);
            pool.close();
        }
        if(mongoTemplateMap.containsKey(key))
            mongoTemplateMap.remove(key);

    }
    public  static <T> T bind(Class<T> clazz, Map properties) {
        ConfigurationPropertySource source = new MapConfigurationPropertySource(properties);
        Binder binder = new Binder(new ConfigurationPropertySource[]{source});
        // 通过类型绑定参数并获得实例对象
        return binder.bind(ConfigurationPropertyName.EMPTY, Bindable.of(clazz)).get();
    }
    public static MongoTemplate getMongoTemplate(String key){
        if(!mongoTemplateMap.containsKey(key))
            return null;
        return mongoTemplateMap.get(key);
    }
}
