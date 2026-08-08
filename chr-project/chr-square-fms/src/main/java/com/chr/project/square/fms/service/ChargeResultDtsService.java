package com.chr.project.square.fms.service;

import com.chr.project.square.fms.entity.ChargeResultDts;

import java.util.List;

public interface ChargeResultDtsService {
    List<ChargeResultDts> selectByHedId(Long hedId);
}
