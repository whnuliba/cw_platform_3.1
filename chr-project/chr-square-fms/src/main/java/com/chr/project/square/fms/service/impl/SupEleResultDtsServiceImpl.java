package com.chr.project.square.fms.service.impl;

import com.chr.project.square.fms.entity.SupEleResultDts;
import com.chr.project.square.fms.mapper.SupEleResultDtsMapper;
import com.chr.project.square.fms.service.SupEleResultDtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupEleResultDtsServiceImpl implements SupEleResultDtsService {

    @Autowired
    private SupEleResultDtsMapper supEleResultDtsMapper;
    @Override
    public List<SupEleResultDts> selectByHedId(Long hedId)
    {
        return supEleResultDtsMapper.selectByHedId(hedId);
    }
}