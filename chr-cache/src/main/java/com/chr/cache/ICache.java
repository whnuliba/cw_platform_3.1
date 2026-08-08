package com.chr.cache;

/**
 * @Class
 * @author: wanghao
 * @Date: 9:37
 * @Version 1.0
 */
public interface ICache<K extends Object,V extends Object> {
  V set(K key,V val);
  V get(K key);
}
