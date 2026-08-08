package com.chr.project.square.fms.service;

import com.chr.project.square.fms.entity.PointsForResultDts;

import java.util.List;

public interface PointsForResultDtsService {
    List<PointsForResultDts> selectByHedId(Long hedId);
}
