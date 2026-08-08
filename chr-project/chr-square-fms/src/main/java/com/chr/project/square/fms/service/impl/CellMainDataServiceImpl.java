package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.project.square.fms.entity.CellMainData;
import com.chr.project.square.fms.mapper.CellMainDataMapper;
import com.chr.project.square.fms.service.CellMainDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class CellMainDataServiceImpl extends BaseLongServiceImpl<CellMainDataMapper, CellMainData> implements CellMainDataService {
    @Autowired
    private CellMainDataMapper cellMainDataMapper;
    @Override
    protected CellMainDataMapper mapper() {
        return cellMainDataMapper;
    }
    @Override
    protected CellMainData defaultModel() {
        return new CellMainData();
    }

    @Override
    public int save(CellMainData cellMainData) {
        if(null!=cellMainData.getId())
        {
            CellMainData c =  cellMainDataMapper.selectByCellType(cellMainData.getCellType());
            if(c!=null){
                 throw  new BussinessException(ErrorCode.UDF_CODE_IS_NOT_NULL);
            }
        }
        return super.save(cellMainData);
    }

    @Override
    public List<CellMainData> selectCellAll() {
        return cellMainDataMapper.selectCellAll();
    }

    @Override
    public CellMainData selectCellMainById(Long id) {
        return cellMainDataMapper.selectByPrimaryKey(id);
    }
}
