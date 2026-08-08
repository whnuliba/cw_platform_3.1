package com.cw.workflow.controller;

import com.chr.common.MyObjectUtils;
import com.chr.common.ValueObject;
import com.chr.common.result.ResponseEntity;
import com.chr.sso.annotation.Anonymous;
import com.cw.workflow.WfConstants;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Author: wanghao
 * @Description: WfConstantController
 * @Date: Create in 14:02 2023/11/1
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-constant")
public class WfConstantController {
    @Anonymous
    @PostMapping("/approveOpinion")
    public ResponseEntity<List<ValueObject>> ApproveOpinion() {
        return ResponseEntity.success(MyObjectUtils.getEnumList(WfConstants.ApproveOpinion.values()));
    }

    @Anonymous
    @PostMapping("/NodeTypes")
    public ResponseEntity<List<ValueObject>> NodeTypes() {
        return ResponseEntity.success(MyObjectUtils.getEnumList(WfConstants.NodeTypes.values()));
    }

    @Anonymous
    @PostMapping("/ReSubmits")
    public ResponseEntity<List<ValueObject>> ReSubmits() {
        return ResponseEntity.success(MyObjectUtils.getEnumList(WfConstants.ReSubmits.values()));
    }
    @Anonymous
    @PostMapping("/wtStates")
    public ResponseEntity<List<ValueObject>> wtStates() {
        return ResponseEntity.success(MyObjectUtils.getEnumList(WfConstants.wtStates.values()));
    }
    @Anonymous
    @PostMapping("/approveStates")
    public ResponseEntity<List<ValueObject>> ApproveStates() {
        return ResponseEntity.success(MyObjectUtils.getEnumList(WfConstants.ApproveStates.values()));
    }

    @Anonymous
    @PostMapping("/ApproveRoles")
    public ResponseEntity<List<ValueObject>> ApproveRoles() {
        return ResponseEntity.success(MyObjectUtils.getEnumList(WfConstants.ApproveRoles.values()));
    }
}
