package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.StringUtil;
import com.chr.common.result.Result;
import com.cw.workflow.mapper.CwWfDocumentModeMapper;
import com.cw.workflow.model.CwWfDocumentMode;
import com.cw.workflow.service.CwWfDocumentModeService;
import com.cw.workflow.service.CwSeqNoGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Author: wanghao
 * @Description: CwWfDocumentModeServiceImpl
 * @Date: Create in 8:51 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwWfDocumentModeServiceImpl extends BaseServiceImpl<CwWfDocumentModeMapper,CwWfDocumentMode> implements CwWfDocumentModeService {
    @Autowired
    private CwWfDocumentModeMapper cwWfDocumentModeMapper;

    private String DOC_NO_KEY = "DOC_MODEL_APPROVE";
    private String DOC_NO_LOCK = "DOC_MODE_APPROVE_LOCK";
    @Autowired
    private CwSeqNoGeneratorService mdmSeqNoGeneratorService;
    @Override
    protected CwWfDocumentModeMapper mapper() {
        return cwWfDocumentModeMapper;
    }
    @Override
    protected CwWfDocumentMode defaultModel() {
        return new CwWfDocumentMode();
    }

    @Override
    public CwWfDocumentMode selectByDocNo(String docNo) {
        return cwWfDocumentModeMapper.selectByDocNo(docNo);
    }

    @Override
    public CwWfDocumentMode selectById(String id) {
        return cwWfDocumentModeMapper.selectByPrimaryKey(id);
    }

    @Override
    public Result updateGraphScript(String id, String graphScript) {
        cwWfDocumentModeMapper.updateGraphScript(graphScript,id);
        return Result.ok(true);
    }

    @Override
    public int save(CwWfDocumentMode cwWfDocApprove) {
        //创建流程编码
        if(cwWfDocApprove!=null && !StringUtil.isNoneEmpty(cwWfDocApprove.getId())){
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
            String dateStr = dateFormat.format(new Date());
            Result<String> result = mdmSeqNoGeneratorService.generatorNo(DOC_NO_KEY,dateStr,6,DOC_NO_LOCK);
            if(!result.isSuccess())
                throw new RuntimeException("获取流程编码失败");
            cwWfDocApprove.setDocNo(result.getData());
        }
        return super.save(cwWfDocApprove);
    }
}
