package com.cw.base.eo;

import java.util.List;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: SqlInserts
 * @Date: Create in 18:20 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class SqlInserts extends SqlInfo {
    private List<Map<String,Object>> data;

    public List<Map<String, Object>> getData() {
        return data;
    }

    public void setData(List<Map<String, Object>> data) {
        this.data = data;
    }
}
