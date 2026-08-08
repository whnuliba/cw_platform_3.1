package com.cw.base.eo;

import java.util.Map;

/**
 * @Author: wanghao
 * @Description: SqlInsert
 * @Date: Create in 18:12 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class SqlInsert extends SqlInfo{

    private Map<String,Object> data;

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}
