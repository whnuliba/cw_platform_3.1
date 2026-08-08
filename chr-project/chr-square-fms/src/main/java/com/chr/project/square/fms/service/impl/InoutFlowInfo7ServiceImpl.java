package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.*;
import com.chr.project.square.fms.pojo.InOutRecordPo;
import com.chr.project.square.fms.service.CellFlowTrackService;
import com.chr.project.square.fms.service.DailyEfficiencyStatisticsService;
import com.chr.project.square.fms.service.InoutFlowInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ClassName InoutFlowInfoServiceImpl
 * Description
 * Create by 王浩
 * Date 2021/7/2 13:39
 */
@Service("inoutFlowInfo7Service")
public class InoutFlowInfo7ServiceImpl implements InoutFlowInfoService {
    @Autowired
    private InoutFlowInfoMapper inoutFlowInfoMapper;
    @Autowired
    private CellFlowMappingMapper cellFlowMappingMapper;
    @Autowired
    private InFlowInfo7Mapper inFlowInfoMapper;
    @Autowired
    private OutFlowInfo7Mapper outFlowInfoMapper;
    @Autowired
    private CellFlowTrackService cellFlowTrackService;
    @Autowired
    private CellUploadMapper cellUploadMapper;
    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;
    @Override
    @Transactional(rollbackFor = Exception.class,isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public int save(InoutFlowInfo inoutFlowInfo) {
        return inoutFlowInfoMapper.insert(inoutFlowInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public int save(InoutFlowInfo inoutFlowInfo, List<CellUploadView> cellUploadViews) {
        CellFlowTrack cellFlowTrack = new CellFlowTrack();
        cellFlowTrack.setId(BaseUtil.getLongId());
        cellFlowTrack.setCreateTime(new Date());
        cellFlowTrack.setProcessId(inoutFlowInfo.getProcessId());
        cellFlowTrack.setExtId(inoutFlowInfo.getActId());
        cellFlowTrack.setInStationTime(inoutFlowInfo.getInStationTime());
        cellFlowTrack.setOutStationTime(inoutFlowInfo.getOutStationTime());
        //更新追溯流程
        for(CellUploadView cellUpload : cellUploadViews){
            CellFlowMapping cellFlowMapping = cellFlowMappingMapper.selectByExtOrCellId(cellUpload.getId(),inoutFlowInfo.getActId());
            if(cellFlowMapping==null)
            {
                cellFlowMapping = new CellFlowMapping();
                cellFlowMapping.setCellId(cellUpload.getId());
                cellFlowMapping.setCellBarCode(cellUpload.getCellBarCode());
                cellFlowMapping.setId(BaseUtil.getLongId());
                cellFlowMapping.setCreateTime(new Date());
                cellFlowMapping.setExtId(inoutFlowInfo.getActId());
                cellFlowMapping.setTrayId(cellUpload.getTrayId());
                int i =  cellFlowMappingMapper.insert(cellFlowMapping);
                if(i<=0)
                    throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
                 i=cellUploadMapper.updateProcessIdByBarCode(inoutFlowInfo.getProcessId(),cellUpload.getCellBarCode());
                if(i<=0 ||i>1)
                    throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
            }
        }
        int i =cellFlowTrackService.save(cellFlowTrack);
        if(i<=0)
            throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        i = inoutFlowInfoMapper.insert(inoutFlowInfo);
        if(i<=0)
            throw new BussinessException(ErrorCode.UPDATE_DATA_EXCEPTION);
        return i;
    }

    @Override
    public Result<Integer> saveInOut(InoutFlowBase inoutFlowBase) {
        if(inoutFlowBase==null || !StringUtil.isNoneEmpty(inoutFlowBase.getId()))
            return Result.ok(false,"参入参数为空或者ID为空");
        //入库
        int i = 0;
        if(inoutFlowBase.getIOFlag()== Constant.IOFlags.IN.getValue()){
//            InoutFlowBase inFlowInfo = inFlowInfoMapper.selectByPrimaryKey(inoutFlowBase.getId());
//           if(null != inFlowInfo){
//               return Result.ok(true);
//           }
            inoutFlowBase.saveInit();
            inoutFlowBase.setId(BaseUtil.getLongId());
            i = inFlowInfoMapper.insert(inoutFlowBase);
        }

        if(inoutFlowBase.getIOFlag()== Constant.IOFlags.OUT.getValue()){
//            InoutFlowBase outFlowInfo = outFlowInfoMapper.selectByPrimaryKey(inoutFlowBase.getId());
//            if(null != outFlowInfo){
//                return Result.ok(true);
//            }
             inoutFlowBase.saveInit();
             inoutFlowBase.setId(BaseUtil.getLongId());
             i = outFlowInfoMapper.insert(inoutFlowBase);
        }
        if(i<0)
            return Result.ok(false);
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,isolation = Isolation.READ_COMMITTED,propagation = Propagation.REQUIRED)
    public Result<Integer> batchSave(List<InoutFlowBase> list) {
        if(list==null || list.size()==0)
            return Result.ok(false,"参入参数为空");
        List<Long> actIds = list.stream().map(c->c.getActId()).collect(Collectors.toList());
        //入库
        int ioflag = list.get(0).getIOFlag();
        int i = 0;
        String trayNo = list.get(0).getTrayNo();
        Long lineId = list.get(0).getLineId();
        String processCode =  list.get(0).getProcessCode();
        String deviceNo ="";
        if(ioflag== Constant.IOFlags.IN.getValue()){
            i = inFlowInfoMapper.insertBatch(list);
            deviceNo ="THF-FMS-IN";
        }
        if(ioflag== Constant.IOFlags.OUT.getValue()){
           List<InOutRecordPo> inOutRecordPos =  inFlowInfoMapper.selectInTimeDescByTrayAndActId(processCode,trayNo,actIds);
           //Map<String,String> map =inOutRecordPos.stream().collect(Collectors.toMap(InOutRecordPo::getCellBarCode,InOutRecordPo::getId))
            final Map<Long,Long> map = new HashMap<Long,Long>();
            inOutRecordPos.forEach(c->{
                if(map.containsKey(c.getActId()))
                    return;
                map.put(c.getActId(),c.getId());
            });
            list.forEach(c->{
                if(map.containsKey(c.getActId()))
                    c.setInId(map.get(c.getActId()));
            });
           i = outFlowInfoMapper.insertBatch(list);
            deviceNo ="THF-FMS-OUT";
        }
        if(i<0){
            throw  new BussinessException(ErrorCode.DATA_UPDATA_FAIL);
        }
        //==========================================出入库统计部分开始=================================
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date dateDay = new Date();
        if(dateDay==null)
            dateDay = new Date();
        String day = dateFormat.format(dateDay);
        Long lineNo =lineId;
        //查询是否存在
        //==========================================出入库统计部分结束=================================
        return Result.ok(i);
    }
}
