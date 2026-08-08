package com.chr.schedule.service.impl;

import com.chr.base.BaseUtil;
import com.chr.common.CurrentUserHolder;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.multds.dynamic.DataSource;
import com.chr.schedule.dto.CustomInfoOutputDto;
import com.chr.schedule.entity.CustomInfoOutput;
import com.chr.schedule.mapper.CustomInfoOutputMapper;
import com.chr.schedule.service.CustomInfoOutputService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @Class CustomInfoOutputServiceImpl
 * @author: wanghao
 * @Date:2022/5/19 9:13
 * @Version 1.0
 */
@Service
public class CustomInfoOutputServiceImpl implements CustomInfoOutputService {
    @Autowired
    private CustomInfoOutputMapper customInfoOutputMapper;
    @Override
    
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> save(CustomInfoOutputDto customInfoOutputDto) {
        if(customInfoOutputDto==null || !StringUtil.isNoneEmpty(customInfoOutputDto.getMark())
           || customInfoOutputDto.getItems()==null || customInfoOutputDto.getItems().size()==0)
            throw new BussinessException("参数为空");
        if(!StringUtil.isNoneEmpty(customInfoOutputDto.getUserName())){
            Object userObj = CurrentUserHolder.getCurrentUser();
            if(userObj==null)
                throw new BussinessException("没有找到指定的用户");
            customInfoOutputDto.setUserName(userObj.toString());
        }
        int count = customInfoOutputMapper.queryCountByUserName(customInfoOutputDto.getUserName(), customInfoOutputDto.getMark());
        if(count>0){
            int i = customInfoOutputMapper.deleteByUserName(customInfoOutputDto.getUserName(), customInfoOutputDto.getMark());
            if(i<=0)
                throw new BussinessException("系统内部错误，可能是删除数据时产生冲突");
        }
        final  List<CustomInfoOutput> list = new ArrayList<>();
        customInfoOutputDto.getItems().forEach(c->{
            CustomInfoOutput customInfoOutput = new CustomInfoOutput();
            customInfoOutput.setId(BaseUtil.getUUID());
            customInfoOutput.setItem(c.getItem());
            customInfoOutput.setItem1(c.getItem1());
            customInfoOutput.setItem2(c.getItem2());
            customInfoOutput.setUserName(c.getItem3());
            customInfoOutput.setUserName(customInfoOutputDto.getUserName());
            customInfoOutput.setMark(customInfoOutputDto.getMark());
            list.add(customInfoOutput);
        });
        int i = customInfoOutputMapper.batchInsert(list);
        if(i<=0)
            throw new BussinessException("新增失败");
        return Result.ok(true);
    }

    @Override
    
    public Result<List<CustomInfoOutput>> query(CustomInfoOutputDto customInfoOutputDto) {
        if(customInfoOutputDto==null || !StringUtil.isNoneEmpty(customInfoOutputDto.getMark()))
            return Result.ok(false);
        if(!StringUtil.isNoneEmpty(customInfoOutputDto.getUserName())){
            Object userObj = CurrentUserHolder.getCurrentUser();
            if(userObj==null)
                throw new BussinessException("没有找到指定的用户");
            customInfoOutputDto.setUserName(userObj.toString());
        }
        return Result.ok(true,customInfoOutputMapper.selectByUserName(customInfoOutputDto.getUserName(), customInfoOutputDto.getMark()));
    }
}
