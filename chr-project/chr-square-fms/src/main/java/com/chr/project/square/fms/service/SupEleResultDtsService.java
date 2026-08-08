package com.chr.project.square.fms.service;

import com.chr.project.square.fms.entity.SupEleResultDts;

import java.util.List;

public interface SupEleResultDtsService {
    List<SupEleResultDts> selectByHedId(Long hedId);
}
