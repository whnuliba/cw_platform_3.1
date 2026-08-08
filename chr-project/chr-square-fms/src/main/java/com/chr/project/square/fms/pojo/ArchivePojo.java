package com.chr.project.square.fms.pojo;

import com.chr.project.square.fms.entity.*;
import lombok.Data;

import java.util.List;
@Data
public class ArchivePojo {
    //处理电芯信息
    private List<CellUploadView> cellUploadViews;
    //处理常温，高温的数据
    private List<InoutFlowBase> inFlowInfo1s;
    private List<InoutFlowBase> inFlowInfo2s;
    private List<InoutFlowBase> inFlowInfo3s;
    private List<InoutFlowBase> inFlowInfo4s;
    private List<InoutFlowBase> inFlowInfo5s;
    private List<InoutFlowBase> inFlowInfo6s;
    private List<InoutFlowBase> inFlowInfo7s;
    private List<InoutFlowBase> inFlowInfo8s;
    private List<InoutFlowBase> outFlowInfo1s;
    private List<InoutFlowBase> outFlowInfo2s;
    private List<InoutFlowBase> outFlowInfo3s;
    private List<InoutFlowBase> outFlowInfo4s;
    private List<InoutFlowBase> outFlowInfo5s;
    private List<InoutFlowBase> outFlowInfo6s;
    private List<InoutFlowBase> outFlowInfo7s;
    private List<InoutFlowBase> outFlowInfo8s;
    //处理化成数据
    private List<ChargeResult> chargeResults;
    private List<ChargeResultDts> chargeResultDts;
    //处理分容数据
    private List<PointsForResult> pointsForResults;
    private List<PointsForResultDts> pointsForResultDts;
    //处理补电数据
    private  List<SupEleResult> supEleResults;
    private List<SupEleResultDts> supEleResultDts;
    //处理OCV DCR
    private List<OCV1> ocv1s;
    private List<OCV2> ocv2s;
    private List<OCV3> ocv3s;
    private List<DCIR> dcirs;
    //处理 二注、焊接、氦检、薄膜
    private List<TwoLiquidProcess> secondLiquids;
    private List<LaserWeld> laserWelds;
    private List<HeCheckProcess> heCheckProcesses;
    private List<CoatingProcess> coatingProcesses;

}
