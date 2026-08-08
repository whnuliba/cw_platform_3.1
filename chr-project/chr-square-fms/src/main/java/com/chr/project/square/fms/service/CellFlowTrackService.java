package com.chr.project.square.fms.service;


import com.chr.project.square.fms.entity.CellFlowTrack;
import com.chr.project.square.fms.entity.CellFlowTrackView;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/29 8:46
 * VERSION 1.0
 */
public interface CellFlowTrackService {
    int save(CellFlowTrack cellFlowTrack);
    List<CellFlowTrackView> selectByCellId(String cellId);
}
