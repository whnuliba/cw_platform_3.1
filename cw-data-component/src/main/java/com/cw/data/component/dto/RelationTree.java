package com.cw.data.component.dto;

import java.util.List;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: RelationTree
 * @Date: Create in 14:04 2023/12/28
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class RelationTree {
    private String id;
    private String pid;
    private Map<String,Object> data;

    private List<RelationTree> children;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    public List<RelationTree> getChildren() {
        return children;
    }

    public void setChildren(List<RelationTree> children) {
        this.children = children;
    }
}
