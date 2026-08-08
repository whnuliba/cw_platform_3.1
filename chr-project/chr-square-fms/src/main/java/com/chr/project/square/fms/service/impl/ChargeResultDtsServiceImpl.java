package com.chr.project.square.fms.service.impl;

import com.chr.project.square.fms.entity.ChargeResultDts;
import com.chr.project.square.fms.mapper.ChargeResultDtsMapper;
import com.chr.project.square.fms.service.ChargeResultDtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChargeResultDtsServiceImpl implements ChargeResultDtsService {

    @Autowired
    private ChargeResultDtsMapper chargeResultDtsMapper;
    @Override
    public List<ChargeResultDts> selectByHedId(Long hedId)
    {
       return chargeResultDtsMapper.selectByHedId(hedId);
    }
}
