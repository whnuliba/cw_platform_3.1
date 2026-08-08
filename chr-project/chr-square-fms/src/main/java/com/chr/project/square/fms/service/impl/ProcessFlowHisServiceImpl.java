package com.chr.project.square.fms.service.impl;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseServiceImpl;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.*;
import com.chr.project.square.fms.service.OrderNoGeneratorService;
import com.chr.project.square.fms.service.ProcessFlowHisService;
import com.chr.project.square.fms.service.ProcessFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.text.MessageFormat;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessFlowHisServiceImpl extends BaseServiceImpl<ProcessFlowHisMapper, ProcessFlowHis> implements ProcessFlowHisService {

    @Autowired
    private ProcessFlowHisMapper processFlowHisMapper;

    @Override
    protected ProcessFlowHisMapper mapper() {
        return processFlowHisMapper;
    }

    @Override
    protected ProcessFlowHis defaultModel() {
        return new ProcessFlowHis();
    }
}
