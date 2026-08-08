package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.StringUtil;
import com.chr.common.ValueObject;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.project.square.fms.entity.CellStateCode;
import com.chr.project.square.fms.mapper.CellStateCodeMapper;
import com.chr.project.square.fms.service.CellStateCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * ClassName CellStateCodeServiceImpl
 * Description
 * Create by 王浩
 * Date 2021/9/13 20:51
 */
@Service
public class CellStateCodeServiceImpl  extends BaseServiceImpl<CellStateCodeMapper, CellStateCode> implements CellStateCodeService {
    @Autowired
    private CellStateCodeMapper cellStateCodeMapper;
    @Override
    protected CellStateCodeMapper mapper() {
        return cellStateCodeMapper;
    }
    @Override
    protected CellStateCode defaultModel() {
        return new CellStateCode();
    }
    @Override
    public int save(CellStateCode cellStateCode) {
        List<ValueObject> valueObjects =  MyObjectUtils.getEnumList(Constant.CellStates.values());
        List<Integer> values = valueObjects.stream().map(c->(int)c.getValue()).collect(Collectors.toList());
        if(values.contains(cellStateCode.getStateValue()))
        {
            throw new BussinessException("编码已经存在");
        }
        CellStateCode cellStateCode1 =null;
        if(!StringUtil.isNoneEmpty(cellStateCode.getId())){
            cellStateCode1 = cellStateCodeMapper.selectByCellStateValue(cellStateCode.getStateValue());
            if(cellStateCode1!=null)
                throw new BussinessException("编码已经存在");
        }
        cellStateCode.setStatus(0);
        return super.save(cellStateCode);
    }

    @Override
    public Page<CellStateCode> getPages(Page<CellStateCode> page) {
        if(page.getRequestData()==null)
            page.setRequestData(defaultModel());
        List<CellStateCode> lst =cellStateCodeMapper.getPage(page);
        List<ValueObject> valueObjects =  MyObjectUtils.getEnumList(Constant.CellStates.values());
        if(page.getRequestData()!=null &&page.getRequestData().getStateValue()!=null)
            valueObjects = valueObjects.stream().filter(c->(int)c.getValue()==(int)page.getRequestData().getStateValue()).collect(Collectors.toList());
        if(page.getRequestData()!=null && StringUtil.isNoneEmpty(page.getRequestData().getStateName()))
            valueObjects = valueObjects.stream().filter(c->c.getValue().equals(page.getRequestData().getStateName())).collect(Collectors.toList());
         List<CellStateCode> sysList = valueObjects.stream().map(c->{
            CellStateCode cellStateCode = new CellStateCode();
            cellStateCode.setStateValue((int)c.getValue());
            cellStateCode.setStateName(c.getName().toString());
            cellStateCode.setStatus(1);
            cellStateCode.setId(BaseUtil.getUUID());
            return cellStateCode;
        }).collect(Collectors.toList());
        int count =cellStateCodeMapper.getTotal(page);
        lst.addAll(sysList);
        return Page.getPage(lst,count);
    }

    @Override
    public List<CellStateCode> selectAll() {
        return cellStateCodeMapper.selectAll() ;
    }
}
