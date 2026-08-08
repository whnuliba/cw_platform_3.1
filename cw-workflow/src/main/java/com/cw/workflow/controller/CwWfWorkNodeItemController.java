package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.chr.common.Request;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.sso.annotation.Anonymous;
import com.cw.workflow.model.CwWfWorkNodeItem;
import com.cw.workflow.model.CwWfWorkNodeLinks;
import com.cw.workflow.service.CwWfWorkNodeItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Author: wanghao
 * @Description: CwWfWorkNodeItemController
 * @Date: Create in 9:35 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-work-node-item")
public class CwWfWorkNodeItemController extends WfBaseController<CwWfWorkNodeItemService, CwWfWorkNodeItem> {
    @Autowired
    private CwWfWorkNodeItemService cwWfWorkNodeItemService;
    @Override
    protected CwWfWorkNodeItemService service() {
        return cwWfWorkNodeItemService;
    }

    @Anonymous
    @PostMapping("queryNextNode")
    public ResponseEntity queryNextNode(@RequestBody Request<NextNode> data){
        if(!Request.isRequest(data))
            throw new BussinessException("参数不能为空");
        return ResponseEntity.success(cwWfWorkNodeItemService.queryNextNode(data.getData().formNo,data.getData().modelNo,data.getData().startType,data.getData().params));
    }
    @Anonymous
    @PostMapping("selectByWfId")
    public ResponseEntity  selectByWfId(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException("参数不能为空");
        return ResponseEntity.success(cwWfWorkNodeItemService.selectByWfId(data.getData()));
    }

    @Anonymous
    @PostMapping("selectNextNodesByNode")
    public ResponseEntity  selectNextNodesByNodeId(@RequestBody  Request<NextNode> data){
        if(!Request.isRequest(data))
            throw new BussinessException("参数不能为空");
        return ResponseEntity.success(cwWfWorkNodeItemService.selectLinksByNodeId(data.getData().formNo,data.getData().modelNo,data.getData().startType,data.getData().params));
    }

    @Anonymous
    @PostMapping("selectNextNodesByCondition")
    public ResponseEntity  selectNextNodesByCondition(@RequestBody  Request<NextNode> data){
        if(!Request.isRequest(data))
            throw new BussinessException("参数不能为空");
        return ResponseEntity.success(cwWfWorkNodeItemService.selectNextNodesByCondition(data.getData().cwWfWorkNodeItem,data.getData().params));
    }

    @PostMapping("createNodeItem")
    public ResponseEntity createNodeItem(@RequestBody Request<CreateNodeItemDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException("参数不能为空");
        Result result = cwWfWorkNodeItemService.createNodeItem(data.getData().getModeId(),data.getData().getItems(),data.getData().getGraph(),data.getData().getNodeLinks());
        return ResponseEntity.success();
    }
    @Anonymous
    @PostMapping("selectNodeItem")
    public ResponseEntity selectNodeItem(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException("参数不能为空");
        return ResponseEntity.success(cwWfWorkNodeItemService.getNodeItem(data.getData()));
    }
    public static class NextNode{
        private CwWfWorkNodeItem cwWfWorkNodeItem;
        private String formNo;  private String modelNo; private  String startType;
        private String params;

        public CwWfWorkNodeItem getCwWfWorkNodeItem() {
            return cwWfWorkNodeItem;
        }

        public void setCwWfWorkNodeItem(CwWfWorkNodeItem cwWfWorkNodeItem) {
            this.cwWfWorkNodeItem = cwWfWorkNodeItem;
        }

        public String getParams() {
            return params;
        }

        public void setParams(String params) {
            this.params = params;
        }

        public String getFormNo() {
            return formNo;
        }

        public void setFormNo(String formNo) {
            this.formNo = formNo;
        }

        public String getModelNo() {
            return modelNo;
        }

        public void setModelNo(String modelNo) {
            this.modelNo = modelNo;
        }

        public String getStartType() {
            return startType;
        }

        public void setStartType(String startType) {
            this.startType = startType;
        }
    }

    public static class CreateNodeItemDto{
        private String modeId;
        private List<CwWfWorkNodeItem> items;

        private List<CwWfWorkNodeLinks> nodeLinks;

        private String graph;

        public String getGraph() {
            return graph;
        }

        public void setGraph(String graph) {
            this.graph = graph;
        }

        public String getModeId() {
            return modeId;
        }

        public void setModeId(String modeId) {
            this.modeId = modeId;
        }

        public List<CwWfWorkNodeItem> getItems() {
            return items;
        }

        public void setItems(List<CwWfWorkNodeItem> items) {
            this.items = items;
        }

        public List<CwWfWorkNodeLinks> getNodeLinks() {
            return nodeLinks;
        }

        public void setNodeLinks(List<CwWfWorkNodeLinks> nodeLinks) {
            this.nodeLinks = nodeLinks;
        }
    }
}
