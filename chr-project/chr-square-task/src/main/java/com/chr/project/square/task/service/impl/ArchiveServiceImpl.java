package com.chr.project.square.task.service.impl;

import com.chr.common.MySerializationUtils;
import com.chr.common.result.Result;
import com.chr.multds.dynamic.DataSource;
import com.chr.project.square.fms.his.entity.*;
import com.chr.project.square.fms.his.mapper.*;
import com.chr.project.square.fms.pojo.ArchivePojo;
import com.chr.project.square.task.service.ArchiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ArchiveServiceImpl implements ArchiveService {

    @Autowired
    private InFlowInfoHis1Mapper inFlowInfoHis1Mapper;
    @Autowired
    private InFlowInfoHis2Mapper inFlowInfoHis2Mapper;
    @Autowired
    private InFlowInfoHis3Mapper inFlowInfoHis3Mapper;
    @Autowired
    private InFlowInfoHis4Mapper inFlowInfoHis4Mapper;
    @Autowired
    private InFlowInfoHis5Mapper inFlowInfoHis5Mapper;


    @Autowired
    private InFlowInfoHis6Mapper inFlowInfoHis6Mapper;
    @Autowired
    private InFlowInfoHis7Mapper inFlowInfoHis7Mapper;
    @Autowired
    private InFlowInfoHis8Mapper inFlowInfoHis8Mapper;

    @Autowired
    private OutFlowInfoHis1Mapper outFlowInfoHis1Mapper;
    @Autowired
    private OutFlowInfoHis2Mapper outFlowInfoHis2Mapper;
    @Autowired
    private OutFlowInfoHis3Mapper outFlowInfoHis3Mapper;
    @Autowired
    private OutFlowInfoHis4Mapper outFlowInfoHis4Mapper;
    @Autowired
    private OutFlowInfoHis5Mapper outFlowInfoHis5Mapper;

    @Autowired
    private OutFlowInfoHis6Mapper outFlowInfoHis6Mapper;
    @Autowired
    private OutFlowInfoHis7Mapper outFlowInfoHis7Mapper;
    @Autowired
    private OutFlowInfoHis8Mapper outFlowInfoHis8Mapper;

    @Autowired
    private SupEleResultDtsHisMapper supEleResultDtsHisMapper;
    @Autowired
    private SupEleResultHisMapper supEleResultHisMapper;
    @Autowired
    private PointsForResultDtsHisMapper pointsForResultDtsHisMapper;
    @Autowired
    private PointsForResultHisMapper pointsForResultHisMapper;
    @Autowired
    private ChargeResultHisMapper chargeResultHisMapper;
    @Autowired
    private ChargeResultDtsHisMapper chargeResultDtsHisMapper;

    @Autowired
    private Ocv1HisMapper ocv1HisMapper;
    @Autowired
    private Ocv2HisMapper ocv2HisMapper;
    @Autowired
    private Ocv3HisMapper ocv3HisMapper;
    @Autowired
    private DcirHisMapper dcirHisMapper;

    @Autowired
    private TwoLiquidProcessHisMapper twoLiquidProcessHisMapper;
    @Autowired
    private LaserWeldHisMapper laserWeldHisMapper;
    @Autowired
    private HecheckProcessHisMapper hecheckProcessHisMapper;
    @Autowired
    private CoatingProcessHisMapper coatingProcessHisMapper;


    @Autowired
    private CellUploadHisMapper cellUploadHisMapper;

    @Override
    @DataSource("c-mes-fms-his")
    @Transactional(rollbackFor = Exception.class)
    public Result archiveInvoke(ArchivePojo archivePojo) {
        /**出入库*/
        //计算时间前缀
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy");
        Date date = new Date();
        String tbSuffix = dateFormat.format(date).equals("2021") ? "2022" : dateFormat.format(date);
        List<InFlowInfoHis1> infoHis1s = new ArrayList<>();
        List<InFlowInfoHis2> infoHis2s = new ArrayList<>();
        List<InFlowInfoHis3> infoHis3s = new ArrayList<>();
        List<InFlowInfoHis4> infoHis4s = new ArrayList<>();
        List<InFlowInfoHis5> infoHis5s = new ArrayList<>();

        List<InFlowInfoHis6> infoHis6s = new ArrayList<>();
        List<InFlowInfoHis7> infoHis7s = new ArrayList<>();
        List<InFlowInfoHis8> infoHis8s = new ArrayList<>();


        List<OutFlowInfoHis1> outFlowInfoHis1s = new ArrayList<>();
        List<OutFlowInfoHis2> outFlowInfoHis2s = new ArrayList<>();
        List<OutFlowInfoHis3> outFlowInfoHis3s = new ArrayList<>();
        List<OutFlowInfoHis4> outFlowInfoHis4s = new ArrayList<>();
        List<OutFlowInfoHis5> outFlowInfoHis5s = new ArrayList<>();

        List<OutFlowInfoHis6> outFlowInfoHis6s = new ArrayList<>();
        List<OutFlowInfoHis7> outFlowInfoHis7s = new ArrayList<>();
        List<OutFlowInfoHis8> outFlowInfoHis8s = new ArrayList<>();


        MySerializationUtils.clone(archivePojo.getInFlowInfo1s(), infoHis1s, InFlowInfoHis1.class);
        if (infoHis1s != null && infoHis1s.size() > 0)
            inFlowInfoHis1Mapper.insertBatch(tbSuffix, infoHis1s);

        MySerializationUtils.clone(archivePojo.getInFlowInfo2s(), infoHis2s, InFlowInfoHis2.class);
        if (infoHis2s != null && infoHis2s.size() > 0)
            inFlowInfoHis2Mapper.insertBatch(tbSuffix, infoHis2s);

        MySerializationUtils.clone(archivePojo.getInFlowInfo3s(), infoHis3s, InFlowInfoHis3.class);
        if (infoHis3s != null && infoHis3s.size() > 0)
            inFlowInfoHis3Mapper.insertBatch(tbSuffix, infoHis3s);

        MySerializationUtils.clone(archivePojo.getInFlowInfo4s(), infoHis4s, InFlowInfoHis4.class);
        if (infoHis4s != null && infoHis4s.size() > 0)
            inFlowInfoHis4Mapper.insertBatch(tbSuffix, infoHis4s);

        MySerializationUtils.clone(archivePojo.getInFlowInfo5s(), infoHis5s, InFlowInfoHis5.class);
        if (infoHis5s != null && infoHis5s.size() > 0)
            inFlowInfoHis5Mapper.insertBatch(tbSuffix, infoHis5s);

        MySerializationUtils.clone(archivePojo.getInFlowInfo6s(), infoHis6s, InFlowInfoHis6.class);
        if (infoHis6s != null && infoHis6s.size() > 0)
            inFlowInfoHis6Mapper.insertBatch(tbSuffix, infoHis6s);

        MySerializationUtils.clone(archivePojo.getInFlowInfo7s(), infoHis7s, InFlowInfoHis7.class);
        if (infoHis7s != null && infoHis7s.size() > 0)
            inFlowInfoHis7Mapper.insertBatch(tbSuffix, infoHis7s);

        MySerializationUtils.clone(archivePojo.getInFlowInfo8s(), infoHis8s, InFlowInfoHis8.class);
        if (infoHis8s != null && infoHis8s.size() > 0)
            inFlowInfoHis8Mapper.insertBatch(tbSuffix, infoHis8s);


        MySerializationUtils.clone(archivePojo.getOutFlowInfo1s(), outFlowInfoHis1s, OutFlowInfoHis1.class);
        if (outFlowInfoHis1s != null && outFlowInfoHis1s.size() > 0)
            outFlowInfoHis1Mapper.insertBatch(tbSuffix, outFlowInfoHis1s);

        MySerializationUtils.clone(archivePojo.getOutFlowInfo2s(), outFlowInfoHis2s, OutFlowInfoHis2.class);
        if (outFlowInfoHis2s != null && outFlowInfoHis2s.size() > 0)
            outFlowInfoHis2Mapper.insertBatch(tbSuffix, outFlowInfoHis2s);

        MySerializationUtils.clone(archivePojo.getOutFlowInfo3s(), outFlowInfoHis3s, OutFlowInfoHis3.class);
        if (outFlowInfoHis3s != null && outFlowInfoHis3s.size() > 0)
            outFlowInfoHis3Mapper.insertBatch(tbSuffix, outFlowInfoHis3s);

        MySerializationUtils.clone(archivePojo.getOutFlowInfo4s(), outFlowInfoHis4s, OutFlowInfoHis4.class);
        if (outFlowInfoHis4s != null && outFlowInfoHis4s.size() > 0)
            outFlowInfoHis4Mapper.insertBatch(tbSuffix, outFlowInfoHis4s);

        MySerializationUtils.clone(archivePojo.getOutFlowInfo5s(), outFlowInfoHis5s, OutFlowInfoHis5.class);
        if (outFlowInfoHis5s != null && outFlowInfoHis5s.size() > 0)
            outFlowInfoHis5Mapper.insertBatch(tbSuffix, outFlowInfoHis5s);



        MySerializationUtils.clone(archivePojo.getOutFlowInfo6s(), outFlowInfoHis6s, OutFlowInfoHis6.class);
        if (outFlowInfoHis6s != null && outFlowInfoHis6s.size() > 0)
            outFlowInfoHis6Mapper.insertBatch(tbSuffix, outFlowInfoHis6s);

        MySerializationUtils.clone(archivePojo.getOutFlowInfo7s(), outFlowInfoHis7s, OutFlowInfoHis7.class);
        if (outFlowInfoHis7s != null && outFlowInfoHis7s.size() > 0)
            outFlowInfoHis7Mapper.insertBatch(tbSuffix, outFlowInfoHis7s);

        MySerializationUtils.clone(archivePojo.getOutFlowInfo8s(), outFlowInfoHis8s, OutFlowInfoHis8.class);
        if (outFlowInfoHis8s != null && outFlowInfoHis8s.size() > 0)
            outFlowInfoHis8Mapper.insertBatch(tbSuffix, outFlowInfoHis8s);


        /**补电*/
        List<SupEleResultHis> supEleResultHis = new ArrayList<>();
        List<SupEleResultDtsHis> supEleResultDtsHis = new ArrayList<>();
        MySerializationUtils.clone(archivePojo.getSupEleResults(), supEleResultHis, SupEleResultHis.class);
        MySerializationUtils.clone(archivePojo.getSupEleResultDts(), supEleResultDtsHis, SupEleResultDtsHis.class);
        if (supEleResultHis != null && supEleResultHis.size() > 0)
            supEleResultHisMapper.insertBatch(tbSuffix, supEleResultHis);
        if (supEleResultDtsHis != null && supEleResultDtsHis.size() > 0)
            supEleResultDtsHisMapper.insertBatch(tbSuffix, supEleResultDtsHis);

        /**分容*/
        List<PointsForResultHis> pointsForResultHis = new ArrayList<>();
        List<PointsForResultDtsHis> pointsForResultDtsHis = new ArrayList<>();
        MySerializationUtils.clone(archivePojo.getPointsForResults(), pointsForResultHis, PointsForResultHis.class);
        MySerializationUtils.clone(archivePojo.getPointsForResultDts(), pointsForResultDtsHis, PointsForResultDtsHis.class);
        if (pointsForResultHis != null && pointsForResultHis.size() > 0)
            pointsForResultHisMapper.insertBatch(tbSuffix, pointsForResultHis);
        if (pointsForResultDtsHis != null && pointsForResultDtsHis.size() > 0)
            pointsForResultDtsHisMapper.insertBatch(tbSuffix, pointsForResultDtsHis);

        /**化成*/
        List<ChargeResultHis> chargeResultHis = new ArrayList<>();
        List<ChargeResultDtsHis> chargeResultDtsHis = new ArrayList<>();
        MySerializationUtils.clone(archivePojo.getChargeResults(), chargeResultHis, ChargeResultHis.class);
        MySerializationUtils.clone(archivePojo.getChargeResultDts(), chargeResultDtsHis, ChargeResultDtsHis.class);
        if (chargeResultHis != null && chargeResultHis.size() > 0)
            chargeResultHisMapper.insertBatch(tbSuffix, chargeResultHis);
        if (chargeResultDtsHis != null && chargeResultDtsHis.size() > 0)
            chargeResultDtsHisMapper.insertBatch(tbSuffix, chargeResultDtsHis);

        /**OCV  DCIR*/
        List<Ocv1His> ocv1His = new ArrayList<>();
        List<Ocv2His> ocv2His = new ArrayList<>();
        List<Ocv3His> ocv3His = new ArrayList<>();
        List<DcirHis> dcirHis = new ArrayList<>();
        MySerializationUtils.clone(archivePojo.getOcv1s(), ocv1His, Ocv1His.class);
        MySerializationUtils.clone(archivePojo.getOcv2s(), ocv2His, Ocv2His.class);
        MySerializationUtils.clone(archivePojo.getOcv3s(), ocv3His, Ocv3His.class);
        MySerializationUtils.clone(archivePojo.getDcirs(), dcirHis, DcirHis.class);
        if (ocv1His != null && ocv1His.size() > 0)
            ocv1HisMapper.insertBatch(tbSuffix, ocv1His);
        if (ocv2His != null && ocv2His.size() > 0)
            ocv2HisMapper.insertBatch(tbSuffix, ocv2His);
        if (ocv3His != null && ocv3His.size() > 0)
            ocv3HisMapper.insertBatch(tbSuffix, ocv3His);
        if (dcirHis != null && dcirHis.size() > 0)
            dcirHisMapper.insertBatch(tbSuffix, dcirHis);

        /**处理 二注、焊接、氦检、包膜*/
        List<TwoLiquidProcessHis> twoLiquidProcessHis = new ArrayList<>();
        List<LaserWeldHis> laserWeldHis = new ArrayList<>();
        List<HecheckProcessHis> hecheckProcessHis = new ArrayList<>();
        List<CoatingProcessHis> coatingProcessHis = new ArrayList<>();
        MySerializationUtils.clone(archivePojo.getSecondLiquids(), twoLiquidProcessHis, TwoLiquidProcessHis.class);
        MySerializationUtils.clone(archivePojo.getLaserWelds(), laserWeldHis, LaserWeldHis.class);
        MySerializationUtils.clone(archivePojo.getHeCheckProcesses(), hecheckProcessHis, HecheckProcessHis.class);
        MySerializationUtils.clone(archivePojo.getCoatingProcesses(), coatingProcessHis, CoatingProcessHis.class);
        if (twoLiquidProcessHis != null && twoLiquidProcessHis.size() > 0)
            twoLiquidProcessHisMapper.insertBatch(tbSuffix, twoLiquidProcessHis);
        if (laserWeldHis != null && laserWeldHis.size() > 0)
            laserWeldHisMapper.insertBatch(tbSuffix, laserWeldHis);
        if (hecheckProcessHis != null && hecheckProcessHis.size() > 0)
            hecheckProcessHisMapper.insertBatch(tbSuffix, hecheckProcessHis);
        if (coatingProcessHis != null && coatingProcessHis.size() > 0)
            coatingProcessHisMapper.insertBatch(tbSuffix, coatingProcessHis);
        /**处理电芯信息*/
        List<CellUploadHis> cellUploadHisMappers = new ArrayList<>();
        MySerializationUtils.clone(archivePojo.getCellUploadViews(), cellUploadHisMappers, CellUploadHis.class);
        if (cellUploadHisMappers != null && cellUploadHisMappers.size() > 0)
            cellUploadHisMapper.insertBatch(tbSuffix, cellUploadHisMappers);
        return Result.ok(true);
    }
}
