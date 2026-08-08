package com.chr.fms.process.service.impl;

import com.chr.base.BaseSerialIdServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.fms.process.ProcessConstant;
import com.chr.fms.process.entity.BusinessApproval;
import com.chr.fms.process.entity.BusinessApprovalUser;
import com.chr.fms.process.mapper.BusinessApprovalMapper;
import com.chr.fms.process.mapper.BusinessApprovalUserMapper;
import com.chr.fms.process.service.BusinessApprovalService;
import com.chr.fms.process.service.OrderNoGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/24 16:58
 * VERSION 1.0
 */
@Service
public class BusinessApprovalServiceImpl  extends BaseSerialIdServiceImpl<BusinessApprovalMapper, BusinessApproval> implements BusinessApprovalService {
    @Autowired
    private BusinessApprovalMapper businessApprovalMapper;

    @Autowired
    private BusinessApprovalUserMapper businessApprovalUserMapper;
    @Override
    protected BusinessApprovalMapper mapper() {
        return businessApprovalMapper;
    }
    @Autowired
    private OrderNoGeneratorService orderNoGeneratorService;
    @Override
    protected BusinessApproval defaultModel() {
        return new BusinessApproval();
    }

    @Override
    public int save(BusinessApproval businessApproval) {
        if(!StringUtil.isNoneEmpty(businessApproval.getBizName()))
            throw new BussinessException(ErrorCode.PARAM_EMPTY);
        if(!StringUtil.isNoneEmpty(businessApproval.getId())){
            Result<String> rs = orderNoGeneratorService.generatorNo(ProcessConstant.APPROVAL_NO, ProcessConstant.APPROVAL_NO, ProcessConstant.APPROVAL_NO);
            if(!rs.isSuccess())
                throw new BussinessException(ErrorCode.CODE_CREATE_ERROR_NULL);
            businessApproval.setBizCode(rs.getData());
        }
        return super.save(businessApproval);
    }

    @Override
    public List<BusinessApprovalUser> selectByBizId(String bizCode) {
        BusinessApproval  businessApproval = businessApprovalMapper.selectByBizCode(bizCode);
        return businessApprovalUserMapper.selectByBizId(businessApproval.getId());
    }

    @Override
    public synchronized int  addApprovalUser(BusinessApprovalUser businessApprovalUser) {
        businessApprovalUser.saveInit();
        businessApprovalUser.setId(BaseUtil.getId());
        BusinessApprovalUser  appUser = businessApprovalUserMapper.selectByBizIdAndUserId(businessApprovalUser.getBizId(),businessApprovalUser.getUserId());
        if(null !=appUser)
            throw new BussinessException(MessageFormat.format("当前用户{0}已经被添加",businessApprovalUser.getUserId()));
        return businessApprovalUserMapper.insert(businessApprovalUser);
    }

    @Override
    public int delApprovalUser(String id) {
        return businessApprovalUserMapper.deleteByPrimaryKey(id);
    }

    @Override
    public BusinessApproval selectByBizCode(String bizCode) {
        return businessApprovalMapper.selectByBizCode(bizCode);
    }
}
