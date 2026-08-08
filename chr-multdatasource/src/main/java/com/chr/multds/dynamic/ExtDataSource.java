package com.chr.multds.dynamic;

import java.util.List;
import java.util.Map;

/**
 * @Class ExtDataSource
 * @author: wanghao
 * @Date:2022/3/29 12:58
 * @Version 1.0
 */
public interface ExtDataSource {
    void addDataSource(List<Map> config);
    void removeDataSource(String key);
}
