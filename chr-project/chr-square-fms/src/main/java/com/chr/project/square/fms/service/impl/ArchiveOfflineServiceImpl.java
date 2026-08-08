package com.chr.project.square.fms.service.impl;

import com.chr.common.result.Result;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.ChargeResult;
import com.chr.project.square.fms.entity.PointsForResult;
import com.chr.project.square.fms.entity.SupEleResult;
import com.chr.project.square.fms.mapper.*;
import com.chr.project.square.fms.pojo.ArchivePojo;
import com.chr.project.square.fms.service.ArchiveOfflineService;
import com.chr.project.square.fms.service.CellUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArchiveOfflineServiceImpl  implements ArchiveOfflineService {
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private TwoLiquidProcessMapper twoLiquidProcessMapper;
    @Autowired
    private LaserWeldMapper laserWeldMapper;
    @Autowired
    private HeCheckProcessMapper heCheckProcessMapper;
    @Autowired
    private CoatingProcessMapper coatingProcessMapper;
    @Autowired
    private OCV1Mapper ocv1Mapper;
    @Autowired
    private OCV2Mapper ocv2Mapper;
    @Autowired
    private OCV3Mapper ocv3Mapper;
    @Autowired
    private DCIRMapper dcirMapper;
    @Autowired
    private InFlowInfo1Mapper inFlowInfo1Mapper;
    @Autowired
    private InFlowInfo2Mapper inFlowInfo2Mapper;
    @Autowired
    private InFlowInfo3Mapper inFlowInfo3Mapper;
    @Autowired
    private InFlowInfo4Mapper inFlowInfo4Mapper;
    @Autowired
    private InFlowInfo5Mapper inFlowInfo5Mapper;

    @Autowired
    private InFlowInfo6Mapper inFlowInfo6Mapper;
    @Autowired
    private InFlowInfo7Mapper inFlowInfo7Mapper;
    @Autowired
    private InFlowInfo8Mapper inFlowInfo8Mapper;

    @Autowired
    private OutFlowInfo1Mapper outFlowInfo1Mapper;
    @Autowired
    private OutFlowInfo2Mapper outFlowInfo2Mapper;
    @Autowired
    private OutFlowInfo3Mapper outFlowInfo3Mapper;
    @Autowired
    private OutFlowInfo4Mapper outFlowInfo4Mapper;
    @Autowired
    private OutFlowInfo5Mapper outFlowInfo5Mapper;

    @Autowired
    private OutFlowInfo6Mapper outFlowInfo6Mapper;
    @Autowired
    private OutFlowInfo7Mapper outFlowInfo7Mapper;
    @Autowired
    private OutFlowInfo8Mapper outFlowInfo8Mapper;
    @Autowired
    private ChargeResultMapper chargeResultMapper;
    @Autowired
    private ChargeResultDtsMapper chargeResultDtsMapper;
    @Autowired
    private PointsForResultMapper pointsForResultMapper;
    @Autowired
    private PointsForResultDtsMapper pointsForResultDtsMapper;
    @Autowired
    private SupEleResultMapper supEleResultMapper;
    @Autowired
    private SupEleResultDtsMapper supEleResultDtsMapper;
    @Autowired
    private DataMigrationBarCodeMapper dataMigrationBarCodeMapper;
    @Override
    public Result<ArchivePojo> queryArchive(List<String> cellBarCodes) {
        if(cellBarCodes==null || cellBarCodes.size()==0)
            return Result.ok(false);
        ArchivePojo archivePojo  = new ArchivePojo();
        //获取立库信息
        archivePojo.setInFlowInfo1s(inFlowInfo1Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setOutFlowInfo1s(outFlowInfo1Mapper.queryArchiveByCellBarCodes(cellBarCodes));

        archivePojo.setInFlowInfo2s(inFlowInfo2Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setOutFlowInfo2s(outFlowInfo2Mapper.queryArchiveByCellBarCodes(cellBarCodes));

        archivePojo.setInFlowInfo3s(inFlowInfo3Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setOutFlowInfo3s(outFlowInfo3Mapper.queryArchiveByCellBarCodes(cellBarCodes));

        archivePojo.setInFlowInfo4s(inFlowInfo4Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setOutFlowInfo4s(outFlowInfo4Mapper.queryArchiveByCellBarCodes(cellBarCodes));

        archivePojo.setInFlowInfo5s(inFlowInfo5Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setOutFlowInfo5s(outFlowInfo5Mapper.queryArchiveByCellBarCodes(cellBarCodes));

        //化成
        archivePojo.setInFlowInfo6s(inFlowInfo6Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setOutFlowInfo6s(outFlowInfo6Mapper.queryArchiveByCellBarCodes(cellBarCodes));

        //分容
        archivePojo.setInFlowInfo7s(inFlowInfo7Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setOutFlowInfo7s(outFlowInfo7Mapper.queryArchiveByCellBarCodes(cellBarCodes));

        //补电
        archivePojo.setInFlowInfo8s(inFlowInfo8Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setOutFlowInfo8s(outFlowInfo8Mapper.queryArchiveByCellBarCodes(cellBarCodes));

        //获取充放电
        //化成
        List<ChargeResult> chargeResults = chargeResultMapper.queryArchiveByCellBarCodes(cellBarCodes);
        if(chargeResults!=null && chargeResults.size()>0){
            List<Long> chargeIds = chargeResults.stream().map(c->c.getId()).collect(Collectors.toList());
            archivePojo.setChargeResults(chargeResults);
            archivePojo.setChargeResultDts(chargeResultDtsMapper.queryArchiveByHedId(chargeIds));
        }
        //分容
        List<PointsForResult> pointsForResult = pointsForResultMapper.queryArchiveByCellBarCodes(cellBarCodes);
        if(pointsForResult!=null && pointsForResult.size()>0){
            List<Long> pointIds = pointsForResult.stream().map(c->c.getId()).collect(Collectors.toList());
            archivePojo.setPointsForResults(pointsForResult);
            archivePojo.setPointsForResultDts(pointsForResultDtsMapper.queryArchiveByHedId(pointIds));
        }
        //补电
        List<SupEleResult> supEleResults  = supEleResultMapper.queryArchiveByCellBarCodes(cellBarCodes);
        if(supEleResults!=null && supEleResults.size()>0){
            List<Long> supIds = supEleResults.stream().map(c->c.getId()).collect(Collectors.toList());
            archivePojo.setSupEleResults(supEleResults);
            archivePojo.setSupEleResultDts(supEleResultDtsMapper.queryArchiveByHedId(supIds));
        }


        //获取OCV

        archivePojo.setOcv1s(ocv1Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setOcv2s(ocv2Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setOcv3s(ocv3Mapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setDcirs(dcirMapper.queryArchiveByCellBarCodes(cellBarCodes));

        //获取单机
        archivePojo.setSecondLiquids(twoLiquidProcessMapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setCoatingProcesses(coatingProcessMapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setHeCheckProcesses(heCheckProcessMapper.queryArchiveByCellBarCodes(cellBarCodes));
        archivePojo.setLaserWelds(laserWeldMapper.queryArchiveByCellBarCodes(cellBarCodes));
        //if(cellUploadViews)
        return Result.ok(archivePojo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRES_NEW)
    public Result deleteOriginalData(List<String> cellBarCodes) {
        //清除电芯
        Result result = cellUploadService.deleteArchiveByCellBarCodes(cellBarCodes);
        if(!result.isSuccess()) return result;
        //清除立库
        inFlowInfo1Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        outFlowInfo1Mapper.deleteArchiveByCellBarCodes(cellBarCodes);

        inFlowInfo2Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        outFlowInfo2Mapper.deleteArchiveByCellBarCodes(cellBarCodes);

        inFlowInfo3Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        outFlowInfo3Mapper.deleteArchiveByCellBarCodes(cellBarCodes);

        inFlowInfo4Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        outFlowInfo4Mapper.deleteArchiveByCellBarCodes(cellBarCodes);

        inFlowInfo5Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        outFlowInfo5Mapper.deleteArchiveByCellBarCodes(cellBarCodes);

        inFlowInfo6Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        outFlowInfo6Mapper.deleteArchiveByCellBarCodes(cellBarCodes);

        inFlowInfo7Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        outFlowInfo7Mapper.deleteArchiveByCellBarCodes(cellBarCodes);

        inFlowInfo8Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        outFlowInfo8Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        //清除充放电
        //化成
        List<ChargeResult> chargeResults = chargeResultMapper.queryArchiveByCellBarCodes(cellBarCodes);
        if(chargeResults!=null && chargeResults.size()>0){
            List<Long> chargeIds = chargeResults.stream().map(c->c.getId()).collect(Collectors.toList());
            chargeResultMapper.deleteArchiveByCellBarCodes(cellBarCodes);
            chargeResultDtsMapper.deleteArchiveByHedId(chargeIds);
        }
        //分容
        List<PointsForResult> pointsForResults = pointsForResultMapper.queryArchiveByCellBarCodes(cellBarCodes);
        if(pointsForResults!=null&&pointsForResults.size()>0){
            List<Long> pointFors = pointsForResults.stream().map(c->c.getId()).collect(Collectors.toList());
            pointsForResultMapper.deleteArchiveByCellBarCodes(cellBarCodes);
            pointsForResultDtsMapper.deleteArchiveByHedId(pointFors);
        }
        List<SupEleResult> supEleResults = supEleResultMapper.queryArchiveByCellBarCodes(cellBarCodes);
        if(supEleResults!=null && supEleResults.size()>0){
            List<Long> supEles = supEleResults.stream().map(c->c.getId()).collect(Collectors.toList());
            supEleResultMapper.deleteArchiveByCellBarCodes(cellBarCodes);
            supEleResultDtsMapper.deleteArchiveByHedId(supEles);
        }
        //清除OCV
        ocv1Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        ocv2Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        ocv3Mapper.deleteArchiveByCellBarCodes(cellBarCodes);
        dcirMapper.deleteArchiveByCellBarCodes(cellBarCodes);
        //清除单机
        twoLiquidProcessMapper.deleteArchiveByCellBarCodes(cellBarCodes);
        heCheckProcessMapper.deleteArchiveByCellBarCodes(cellBarCodes);
        coatingProcessMapper.deleteArchiveByCellBarCodes(cellBarCodes);
        laserWeldMapper.deleteArchiveByCellBarCodes(cellBarCodes);
        //删除归档数据
        dataMigrationBarCodeMapper.deleteArchiveByCellBarCodes(cellBarCodes);

        return Result.ok(true);
    }
}
