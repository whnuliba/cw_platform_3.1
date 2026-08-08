package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.OneLiquidProcessDto;
import com.chr.project.square.fms.entity.CellFlowMapping;
import com.chr.project.square.fms.entity.CellFlowTrack;
import com.chr.project.square.fms.entity.CellUpload;
import com.chr.project.square.fms.entity.OneLiquidProcess;
import com.chr.project.square.fms.mapper.CellFlowMappingMapper;
import com.chr.project.square.fms.mapper.CellUploadMapper;
import com.chr.project.square.fms.mapper.OneLiquidProcessMapper;
import com.chr.project.square.fms.service.CellFlowTrackService;
import com.chr.project.square.fms.service.OneLiquidProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/28 14:52
 * VERSION 1.0
 */
@Service
public class OneLiquidProcessServiceImpl extends BaseLongServiceImpl<OneLiquidProcessMapper, OneLiquidProcess> implements OneLiquidProcessService {
    @Autowired
    private OneLiquidProcessMapper oneLiquidProcessMapper;
    @Override
    protected OneLiquidProcessMapper mapper() {
        return oneLiquidProcessMapper;
    }

    @Autowired
    private CellUploadMapper cellUploadMapper;

    @Autowired
    private CellFlowMappingMapper cellFlowMappingMapper;

    @Autowired
    private CellFlowTrackService cellFlowTrackService;
    @Override
    protected OneLiquidProcess defaultModel() {
        return new OneLiquidProcess();
    }

    @Override
    public Page<OneLiquidProcess> getOneLiquidProcess(Page<OneLiquidProcessDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new OneLiquidProcessDto());
        List<OneLiquidProcess> lst =mapper().getOneLiquidProcess(page);
        int count = mapper().getOneLiquidProcessTotal(page);
        return Page.getPage(lst,count);
    }

    /**
     * 一次注的更新工序
     * @param oneLiquidProcess
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public int save(OneLiquidProcess oneLiquidProcess) {
        //查询电芯
        CellUpload cellUpload = cellUploadMapper.selectByCellBarCode(oneLiquidProcess.getCellBarCode());

        if(null ==cellUpload)
            throw new BussinessException(ErrorCode.CELL_ISNULL);
        CellFlowTrack cellFlowTrack = new CellFlowTrack();
        cellFlowTrack.setId(BaseUtil.getLongId());
        cellFlowTrack.setCreateTime(new Date());
        cellFlowTrack.setProcessId(oneLiquidProcess.getProcessId());
        cellFlowTrack.setExtId(cellUpload.getId());
        cellFlowTrack.setInStationTime(oneLiquidProcess.getInStation());
        cellFlowTrack.setOutStationTime(oneLiquidProcess.getInStation());
        CellFlowMapping cellFlowMapping = cellFlowMappingMapper.selectByExtOrCellId(cellUpload.getId(),cellUpload.getId());
        if(cellFlowMapping==null)
        {
            cellFlowMapping = new CellFlowMapping();
            cellFlowMapping.setCellId(cellUpload.getId());
            cellFlowMapping.setCellBarCode(oneLiquidProcess.getCellBarCode());
            cellFlowMapping.setId(BaseUtil.getLongId());
            cellFlowMapping.setCreateTime(new Date());
            cellFlowMapping.setExtId(cellUpload.getId());
            cellFlowMapping.setTrayId(cellUpload.getTrayId());
            int i =  cellFlowMappingMapper.insert(cellFlowMapping);
            if(i<=0)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        }
        //获取出入站时间、以及工序
        oneLiquidProcess.setId(BaseUtil.getLongId());
        oneLiquidProcess.saveInit();
        int i =cellFlowTrackService.save(cellFlowTrack);
        if(i<=0)
            throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        //更新电芯当前的工艺
        i = cellUploadMapper.updateProcessIdByBarCode(oneLiquidProcess.getProcessId(),oneLiquidProcess.getCellBarCode());
        if(i<=0 || i>1)
            throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        return oneLiquidProcessMapper.insert(oneLiquidProcess);
    }
}
