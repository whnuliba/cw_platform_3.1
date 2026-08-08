package com.chr.project.square.wcs.service.impl;

import com.chr.common.result.Page;
import com.chr.project.square.wcs.dto.CarryTaskinfoHisDto;
import com.chr.project.square.wcs.entity.CarryTaskPostDetail;
import com.chr.project.square.wcs.entity.CarryTaskInfoHis;
import com.chr.project.square.wcs.entity.CarryTaskPostDetailHis;
import com.chr.project.square.wcs.mapper.CarryTaskInfoHisMapper;
import com.chr.project.square.wcs.mapper.CarryTaskPostDetailHisMapper;
import com.chr.project.square.wcs.service.CarryTaskHisInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CarryTaskHisInfoServiceImpl implements CarryTaskHisInfoService {

    @Autowired
    private CarryTaskInfoHisMapper carryTaskInfoMapper;

    @Autowired
    private CarryTaskPostDetailHisMapper carryTaskPostDetailMapper;

    @Override
    public Page<CarryTaskInfoHis> getCarryTaskHisInfo(Page<CarryTaskinfoHisDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new CarryTaskinfoHisDto());
        List<CarryTaskInfoHis> lst =carryTaskInfoMapper.getCarryTaskHisInfo(page);
        int count = carryTaskInfoMapper.getCarryTaskHisInfoTotal(page);
        return Page.getPage(lst,count);
    }

    @Override
    public  List<CarryTaskPostDetailHis> selectByTaskGroupId(String groupId) {
        return carryTaskPostDetailMapper.selectByTaskGroupId(groupId);
    }


}