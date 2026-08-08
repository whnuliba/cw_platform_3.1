package com.chr.schedule.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DataSource;
import com.chr.schedule.entity.ConstantCode;
import com.chr.schedule.mapper.ConstantCodeMapper;
import com.chr.schedule.service.ConstantCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Class ConstantCodeServiceImpl
 * @author: wanghao
 * @Date:2022/3/10 19:07
 * @Version 1.0
 */
@Service
public class ConstantCodeServiceImpl  extends BaseServiceImpl<ConstantCodeMapper, ConstantCode> implements ConstantCodeService {
    @Autowired
    private ConstantCodeMapper constantCodeMapper;
    @Override
    protected ConstantCodeMapper mapper() {
        return constantCodeMapper;
    }

    @Override
    protected ConstantCode defaultModel() {
        return new ConstantCode();
    }

    @Override
    
    public int save(ConstantCode constantCode) {
        if(!StringUtil.isNoneEmpty(constantCode.getId())) {
            ConstantCode cons = constantCodeMapper.selectByBizTypeAndBizCode(constantCode.getBizType(), constantCode.getBizCode());
            if (cons != null)
                throw new BussinessException("当前类别" + constantCode.getBizType() + "编码" + constantCode.getBizCode() + "已经存在");
        }
        return super.save(constantCode);
    }

    @Override
    
    public Page<ConstantCode> getPages(Page<ConstantCode> page) {
        return super.getPages(page);
    }

    @Override
    
    public ConstantCode selectByBizTypeAndBizCode(String bizType, String bizCode) {
        return constantCodeMapper.selectByBizTypeAndBizCode(bizType,bizCode);
    }

    @Override
    
    public int del(String Id) {
        return super.del(Id);
    }

    @Override
    
    public List<ConstantCode> selectByBizType(String bizType) {
        return constantCodeMapper.selectByBizType(bizType);
    }
}
