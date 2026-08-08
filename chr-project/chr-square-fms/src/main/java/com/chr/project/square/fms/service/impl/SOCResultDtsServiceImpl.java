package com.chr.project.square.fms.service.impl;

import com.chr.project.square.fms.entity.SOCResultDts;
import com.chr.project.square.fms.mapper.SOCResultDtsMapper;
import com.chr.project.square.fms.service.SOCResultDtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SOCResultDtsServiceImpl implements SOCResultDtsService {

    @Autowired
    private SOCResultDtsMapper socResultDtsMapper;
    @Override
    public List<SOCResultDts> selectByHedId(Long hedId)
    {
        return socResultDtsMapper.selectByHedId(hedId);
    }
}