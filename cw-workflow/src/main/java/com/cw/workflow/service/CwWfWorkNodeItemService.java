package com.cw.workflow.service;

import com.chr.base.BaseService;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.cw.workflow.dto.NodeItemDto;
import com.cw.workflow.model.CwWfWorkNodeItem;
import com.cw.workflow.model.CwWfWorkNodeLinks;

import java.util.List;

/**
 * @Author: wanghao
 * @Description: CwWfWorkNodeItemService
 * @Date: Create in 9:09 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface CwWfWorkNodeItemService extends BaseService<CwWfWorkNodeItem> {
    public CwWfWorkNodeItem queryNextNode(String formId,String modelNo,String startType,String params);
    Result createNodeItem(String modeId,List<CwWfWorkNodeItem> data,String graph,List<CwWfWorkNodeLinks> nodeLinks);

    List<CwWfWorkNodeItem> selectByWfId(String wfId);

    CwWfWorkNodeItem getNodeItem(String id);
    NodeItemDto selectLinksByNodeId(String formId, String modelNo, String startType, String params);
    CwWfWorkNodeItem selectNextNodesByCondition(CwWfWorkNodeItem cwWfWorkNodeItem,String params);
}
