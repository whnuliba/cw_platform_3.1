package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.project.square.fms.entity.TrayOrToolInfo;
import com.chr.project.square.fms.mapper.TrayOrToolInfoMapper;
import com.chr.project.square.fms.service.TrayOrToolInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/25 12:44
 * VERSION 1.0
 */
@Service
public class TrayOrToolInfoServiceImpl extends BaseLongServiceImpl<TrayOrToolInfoMapper, TrayOrToolInfo> implements TrayOrToolInfoService {
    @Autowired
    private TrayOrToolInfoMapper trayOrToolInfoMapper;
    @Override
    protected TrayOrToolInfoMapper mapper() {
        return trayOrToolInfoMapper;
    }

    @Override
    protected TrayOrToolInfo defaultModel() {
        return new TrayOrToolInfo();
    }

    @Override
    public int save(TrayOrToolInfo trayOrToolInfo) {
        if(!StringUtils.hasText(trayOrToolInfo.getTrayNo()))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        if(null!=trayOrToolInfo.getId()){
            TrayOrToolInfo ttl = trayOrToolInfoMapper.selectByTrayNo(trayOrToolInfo.getTrayNo());
            if(ttl!=null)
                throw new BussinessException(ErrorCode.UDF_CODE_IS_NOT_NULL);
        }
        return super.save(trayOrToolInfo);
    }


    @Override
    public TrayOrToolInfo selectByTrayNo(String trayNo) {
        return trayOrToolInfoMapper.selectByTrayNo(trayNo);
    }

    @Override
    public List<TrayOrToolInfo> queryByBatchTrayNo(List<String> trayNos) {
        return trayOrToolInfoMapper.queryByBatchTrayNo(trayNos);
    }
}
