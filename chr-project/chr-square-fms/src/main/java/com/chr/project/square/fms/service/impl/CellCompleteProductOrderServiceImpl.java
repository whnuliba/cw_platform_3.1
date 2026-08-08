package com.chr.project.square.fms.service.impl;

import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.CellCompleteProductOrderDto;
import com.chr.project.square.fms.entity.CellCompleteProductOrder;
import com.chr.project.square.fms.mapper.CellCompleteProductOrderMapper;
import com.chr.project.square.fms.service.CellCompleteProductOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
@Service
public class CellCompleteProductOrderServiceImpl implements CellCompleteProductOrderService {
    @Autowired
    private CellCompleteProductOrderMapper cellCompleteProductOrderMapper;
    @Override
    //@Transactional(rollbackFor = Exception.class,isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public int batchInsert(List<CellCompleteProductOrder> list) {
        return cellCompleteProductOrderMapper.batchInsert(list);
    }

    @Override
    public List<CellCompleteProductOrder> selectByCellList(List<String> list) {
        return cellCompleteProductOrderMapper.selectByCellList(list);
    }

    @Override
    public int selectCountByCellList(List<String> list) {
        return cellCompleteProductOrderMapper.selectCountByCellList(list);
    }

    @Override
    public Page<CellCompleteProductOrder> getPages(Page<CellCompleteProductOrderDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new CellCompleteProductOrderDto());
        List<CellCompleteProductOrder> lst = cellCompleteProductOrderMapper.getPageNew(page);
        int count = cellCompleteProductOrderMapper.getTotalNew(page);
        return Page.getPage(lst,count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteByCellArray(String... list) {
        if(list==null|| list.length==0)
            return 0;
        return cellCompleteProductOrderMapper.deleteByCellList(Arrays.asList(list));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteByCellList(List<String> list) {
        if(list==null|| list.size()==0)
            return 0;
        return cellCompleteProductOrderMapper.deleteByCellList(list);
    }

    @Override
    public List<CellCompleteProductOrder> selectLineAndOrderByCellList(List<String> list) {
        if(list==null|| list.size()==0)
            return new ArrayList<>();
        return cellCompleteProductOrderMapper.selectLineAndOrderByCellList(list);
    }

    @Override
    public int deleteByCreateTime(String time) {
        return cellCompleteProductOrderMapper.deleteByCreateTime(time);
    }
}
