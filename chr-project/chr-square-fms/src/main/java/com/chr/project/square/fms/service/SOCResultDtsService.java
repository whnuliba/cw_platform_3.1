package com.chr.project.square.fms.service;

import com.chr.project.square.fms.entity.SOCResultDts;

import java.util.List;

public interface SOCResultDtsService {
    List<SOCResultDts> selectByHedId(Long hedId);
}
