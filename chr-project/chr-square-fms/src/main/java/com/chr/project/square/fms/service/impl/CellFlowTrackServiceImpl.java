package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.project.square.fms.entity.CellFlowTrack;
import com.chr.project.square.fms.entity.CellFlowTrackView;
import com.chr.project.square.fms.mapper.CellFlowTrackMapper;
import com.chr.project.square.fms.mapper.CellFlowTrackViewMapper;
import com.chr.project.square.fms.service.CellFlowTrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/29 8:46
 * VERSION 1.0
 */
@Service
public class CellFlowTrackServiceImpl  implements CellFlowTrackService {
    @Autowired
    private CellFlowTrackMapper cellFlowTrackMapper;
    @Autowired
    private CellFlowTrackViewMapper cellFlowTrackViewMapper;
    @Override
    public int save(CellFlowTrack cellFlowTrack) {
        return cellFlowTrackMapper.insert(cellFlowTrack);
    }
    @Override
    public List<CellFlowTrackView> selectByCellId(String cellId) {
        return cellFlowTrackViewMapper.selectByCellId(cellId);
    }

}
