package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.project.square.fms.entity.FmsSubmitWorkToSap;
import com.chr.project.square.fms.mapper.FmsSubmitWorkToSapMapper;
import com.chr.project.square.fms.service.FmsSubmitWorkToSapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FmsSubmitWorkToSapServiceImpl  extends BaseLongServiceImpl<FmsSubmitWorkToSapMapper, FmsSubmitWorkToSap> implements FmsSubmitWorkToSapService {
    @Autowired
    private FmsSubmitWorkToSapMapper fmsSubmitWorkToSapMapper;
    @Override
    protected FmsSubmitWorkToSapMapper mapper() {
        return fmsSubmitWorkToSapMapper;
    }

    @Override
    protected FmsSubmitWorkToSap defaultModel() {
        return new FmsSubmitWorkToSap();
    }

    @Override
    public int insertBatch(List<FmsSubmitWorkToSap> data) {
        return fmsSubmitWorkToSapMapper.insertBatch(data);
    }

    @Override
    public List<FmsSubmitWorkToSap> selectBySubState(String orderNo, Integer subState) {
        return fmsSubmitWorkToSapMapper.selectBySubState(orderNo,subState);
    }

    @Override
    public List<String> selectOrderNo(Integer subState) {
        return fmsSubmitWorkToSapMapper.selectOrderNo(subState);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int updateSubByCells(Integer subState,List<String> list) {
       int i =  fmsSubmitWorkToSapMapper.updateSubByCells(subState,list);
       if(i<=0)
           new BussinessException(ErrorCode.UPDATE_FAIL);
        return i;
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int updateStatusByCells(Integer status, String message, List<String> list) {
        int i =  fmsSubmitWorkToSapMapper.updateStatusByCells(status,message,list);
        if(i<=0)
            new BussinessException(ErrorCode.UPDATE_FAIL);
        return i;
    }

    @Override
    public int deleteByCreateTime(String time) {
        return fmsSubmitWorkToSapMapper.deleteByCreateTime(time);
    }
}
