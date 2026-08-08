package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.ProcessInfo;
import com.chr.project.square.fms.entity.SplitPltApply;
import com.chr.project.square.fms.mapper.ProcessInfoMapper;
import com.chr.project.square.fms.mapper.SplitPltApplyMapper;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.SplitPltApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * ClassName SplitPltApplyServiceImpl
 * Description
 * Create by 王浩
 * Date 2021/7/2 19:28
 */
@Service
public class SplitPltApplyServiceImpl  extends BaseLongServiceImpl<SplitPltApplyMapper, SplitPltApply> implements SplitPltApplyService {
    @Autowired
    private SplitPltApplyMapper splitPltApplyMapper;
    @Autowired
    private PltInfoService pltInfoService;
    @Override
    protected SplitPltApplyMapper mapper() {
        return splitPltApplyMapper;
    }

    @Override
    protected SplitPltApply defaultModel() {
        return new SplitPltApply();
    }

    @Override
    public SplitPltApply selectByTrayNo(String trayNo) {
        return splitPltApplyMapper.selectByTrayNo(trayNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int save(SplitPltApply splitPltApply) {
//        int i =pltInfoService.updateStatusByTrayNo(MyConstant.PltStates.SPLIT.getValue(),MyConstant.PltStates.BIND.getValue(),splitPltApply.getTrayNo());
//        if(i<=0)
//            throw new BussinessException(ErrorCode.UPDATE_FAIL);
        int i = splitPltApplyMapper.insert(splitPltApply);
        if(i<=0)
            throw new BussinessException(ErrorCode.UPDATE_FAIL);
        return i;
    }
}
