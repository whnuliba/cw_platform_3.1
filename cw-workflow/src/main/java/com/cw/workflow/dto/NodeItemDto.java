package com.cw.workflow.dto;

import com.cw.workflow.model.CwWfWorkNodeItem;

import java.util.List;

/**
 * @Author: wanghao
 * @Description: NodeItemDto
 * @Date: Create in 22:49 2024/5/23
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class NodeItemDto {
    private List<CwWfWorkNodeItem> nextNodeItems;
    private CwWfWorkNodeItem currentNodeItem;

    public NodeItemDto(List<CwWfWorkNodeItem> nextNodeItems, CwWfWorkNodeItem currentNodeItem) {
        this.nextNodeItems = nextNodeItems;
        this.currentNodeItem = currentNodeItem;
    }

    public List<CwWfWorkNodeItem> getNextNodeItems() {
        return nextNodeItems;
    }

    public void setNextNodeItems(List<CwWfWorkNodeItem> nextNodeItems) {
        this.nextNodeItems = nextNodeItems;
    }

    public CwWfWorkNodeItem getCurrentNodeItem() {
        return currentNodeItem;
    }

    public void setCurrentNodeItem(CwWfWorkNodeItem currentNodeItem) {
        this.currentNodeItem = currentNodeItem;
    }
}
