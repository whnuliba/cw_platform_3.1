package com.cw.workflow.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.cw.workflow.model.CwWfDocumentMode;

/**
 * @Author: wanghao
 * @Description: CwWfDocumentModeService
 * @Date: Create in 8:50 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface CwWfDocumentModeService extends BaseService<CwWfDocumentMode> {
    CwWfDocumentMode selectByDocNo(String docNo);

    CwWfDocumentMode selectById(String id);

    Result updateGraphScript(String id, String graphScript);



}
