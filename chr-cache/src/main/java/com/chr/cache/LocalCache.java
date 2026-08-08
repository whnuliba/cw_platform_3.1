package com.chr.cache;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Class wanghao
 * @author: wanghao
 * @Date:2021-12-08 9:25
 * @Version 1.0
 */
public  class LocalCache<K,V> implements ICache<K, V> {
    private final static Map<Object,Object> cache  = new ConcurrentHashMap<Object,Object>();
    private LocalCache(){};
    private static volatile LocalCache localCache;
    public static LocalCache getInstance() {
        if (null == localCache) {
            synchronized (LocalCache.class) {
                if(null == localCache) {
                    localCache = new LocalCache();
                }
            }
        }
        return localCache;
    }
    @Override
    public Object set(Object key, Object val) {
        return cache.put(key,val);
    }

    @Override
    public Object get(Object key) {
        if(!cache.containsKey(key))
            return null;
        return cache.get(key);
    }
}
