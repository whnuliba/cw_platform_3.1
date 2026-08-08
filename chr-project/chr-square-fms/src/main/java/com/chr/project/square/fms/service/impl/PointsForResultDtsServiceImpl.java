package com.chr.project.square.fms.service.impl;

import com.chr.project.square.fms.entity.PointsForResultDts;
import com.chr.project.square.fms.mapper.PointsForResultDtsMapper;
import com.chr.project.square.fms.service.PointsForResultDtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PointsForResultDtsServiceImpl implements PointsForResultDtsService {

    @Autowired
    private PointsForResultDtsMapper pointsForResultDtsMapper;
    @Override
    public List<PointsForResultDts> selectByHedId(Long hedId)
    {
        return pointsForResultDtsMapper.selectByHedId(hedId);
    }
}