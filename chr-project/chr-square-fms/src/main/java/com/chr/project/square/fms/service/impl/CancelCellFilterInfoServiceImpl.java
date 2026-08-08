package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.CancelCellFilterInfo;
import com.chr.project.square.fms.mapper.CancelCellFilterInfoMapper;
import com.chr.project.square.fms.service.CancelCellFilterInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.text.MessageFormat;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/16 9:37
 * VERSION 1.0
 */
@Service
public class CancelCellFilterInfoServiceImpl extends BaseServiceImpl<CancelCellFilterInfoMapper, CancelCellFilterInfo> implements CancelCellFilterInfoService {
    @Autowired
    private CancelCellFilterInfoMapper cancelCellFilterInfoMapper;
    @Override
    protected CancelCellFilterInfoMapper mapper() {
        return cancelCellFilterInfoMapper;
    }

    @Override
    protected CancelCellFilterInfo defaultModel() {
        return new CancelCellFilterInfo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public Result batchSave(List<CancelCellFilterInfo> cancelCellFilterInfoList) {
        if(cancelCellFilterInfoList == null || cancelCellFilterInfoList.size()==0)
            return Result.ok(false);
        int i = cancelCellFilterInfoMapper.batchInsert(cancelCellFilterInfoList);
        if(i<=0)
            throw new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        return Result.ok(true);
    }
}
