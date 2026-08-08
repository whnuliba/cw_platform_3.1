package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.project.square.fms.entity.LineInfo;
import com.chr.project.square.fms.mapper.LineInfoMapper;
import com.chr.project.square.fms.service.LineInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/29 9:53
 * VERSION 1.0
 */
@Service
public class LineInfoServiceImpl extends BaseLongServiceImpl<LineInfoMapper, LineInfo> implements LineInfoService {
    @Autowired
    private LineInfoMapper lineInfoMapper;
    @Override
    protected LineInfoMapper mapper() {
        return lineInfoMapper;
    }

    @Override
    protected LineInfo defaultModel() {
        return new LineInfo();
    }

    @Override
    public int save(LineInfo lineInfo) {
        LineInfo line =  lineInfoMapper.selectByLineNo(lineInfo.getLineNo());
        if(!StringUtil.isNoneEmpty(lineInfo.getId()) && null!=line)
            throw new BussinessException(ErrorCode.UDF_CODE_IS_NOT_NULL);
        return super.save(lineInfo);
    }

    @Override
    public List<LineInfo> queryAll() {
        return lineInfoMapper.queryAll();
    }

    @Override
    public LineInfo selectByLineNo(String lineNo) {
        return lineInfoMapper.selectByLineNo(lineNo);
    }
}
