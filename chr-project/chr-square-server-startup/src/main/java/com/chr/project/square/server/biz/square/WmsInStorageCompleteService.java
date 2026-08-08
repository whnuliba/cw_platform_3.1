package com.chr.project.square.server.biz.square;

import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.dto.PltOutStationCheckDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.service.*;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;



/**
 * @author wanghao
 * @date 2021/8/12 10:22
 * VERSION 1.0
 * 常温3报工
 * 1.判断上传信息是否合格（设备编码，货架号，托盘条码，静置时间，工序编码）
 * 2.根据托盘条码查询组盘信息（需要存在）
 * 3.根据托盘条码查询电池信息（需要存在）
 * 4.根据工序编码获取FMS当前工序（需要存在）
 * 5.据设备所有电池条码查询电池信息，判断是否存在多种电芯类型（只能一种）
 * 6.检查工序是否正确
 * 7.检查FMS电池和设备发送过来的电池 条码和通道是否相同（需要相同）
 * 8.电池合格的写入fmsSubmitWorkToSap
 */
public class WmsInStorageCompleteService extends AbstractDeviceParse<PltOutStationCheckDto> {
    private final static String WMS_IN_S_P = "G7016";//需要报工的工序
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private FmsSubmitWorkToSapService fmsSubmitWorkToSapService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private ProcessInfoService processInfoService;
    @Autowired
    private PlatformTransactionManager platformTransactionManager;
    @Autowired
    private TransactionDefinition transactionDefinition;
    @Override
    protected ResponseEntity<Object> execute(PltOutStationCheckDto device) {
        if(device==null || device.getCells()==null || device.getCells().size()==0)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty(device.getDeviceNo()))
            return ResponseEntity.error("设备编码为空");
        if(!StringUtil.isNoneEmpty(device.getRackCode()))
            return ResponseEntity.error("货架号为空");
        if(!StringUtil.isNoneEmpty(device.getTrayNo()))
            return ResponseEntity.error("托盘条码为空");
        if(!StringUtil.isNoneEmpty(device.getProcessCode()))
            return ResponseEntity.error("工序不能为空");
        //是否需要判断时间，满足时间方形不满足NG
        //判断是否有组盘信息
        PltInfo pltInfo = pltInfoService.selectByTrayNo(device.getTrayNo());
        if(pltInfo==null)
            return ResponseEntity.error(MessageFormat.format("查询到当前托盘{0}的没有找到组盘信息",device.getTrayNo()));
        //电芯校验,状态校验
        Result<List<CellUploadView>> result = cellUploadService.wcsRequestSplit(device.getTrayNo());
        if(!result.isSuccess())
        {
            return ResponseEntity.error(MessageFormat.format("查询到当前托盘{0}的数据为空",device.getTrayNo()));
        }
        //获取当前工序
        ProcessInfo processInfo =processInfoService.selectByProcessCode(device.getProcessCode());
        if(processInfo==null)
            return ResponseEntity.error(MessageFormat.format("工序{0}在当前系统不存在",device.getProcessCode()));
        List<CellUploadView> list = result.getData();
        List<BindCellDto> allCellDtos = device.getCells();
        //处理假电芯
        List<BindCellDto>  cellDtos = allCellDtos.stream().filter(c-> !Constant.FAKE_CELL_BARCODE.equals(c.getCellBarCode())).collect(Collectors.toList());
        if(allCellDtos == null || allCellDtos.size()==0)
            return ResponseEntity.error(MessageFormat.format("托盘号{0}当前电芯数据状态存在异常，原因：请求电芯明细为空"
                    ,device.getTrayNo()));
        //检查电芯类型
        List<String> cellTypes = list.stream().map(c->c.getCellType()).distinct().collect(Collectors.toList());
        if(cellTypes.size()>1 || cellTypes.size()<1)
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：电芯类型不唯一"
                    ,device.getTrayNo(),device.getRackCode()));

        List<String> processCodes = list.stream().map(c->c.getProcessCode()).distinct().collect(Collectors.toList());
        /** 临时拿掉NG的电芯 edit by wanghao 2021-11-19 16.40 后期筛选启用后，需要做拦截
        if(!processCodes.contains(device.getProcessCode())){
            //全盘工序异常
            return ResponseEntity.error("全盘工序异常");
        }
        if(processCodes.size()>1)
            return ResponseEntity.error("存在不同工序");
         */
        if(!WMS_IN_S_P.equals(device.getProcessCode()))
        {
            return ResponseEntity.error(MessageFormat.format("当前工序{0}不可报工",device.getProcessCode()));
        }
        if(cellDtos.size()!=list.size()){
            return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：系统记录的电芯数量{2},设备上报的数量{3}不一致"
                    ,device.getTrayNo(),device.getRackCode(),list.size(),cellDtos.size()));
        }
        Map<String,CellUploadView> oMap = list.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode, c->{
            return c;
        }));
        //过滤假电芯条码
        Map<String,BindCellDto> nMap = cellDtos.stream().collect(Collectors.toMap(BindCellDto::getCellBarCode,c->{
            return c;
        }));
        List<String> barcodeList = cellDtos.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        List<BindCellDto> bindCellDtos = new ArrayList<>();

        //获取工艺流程
        //获取电池型号
        String cellType = list.get(0).getCellType();
        //通道一致性校验
        List<FmsSubmitWorkToSap> fmsSubmitWorkToSaps = new ArrayList<>();
        for(String barcode :barcodeList){
            FmsSubmitWorkToSap fmsSubmitWorkToSap = new FmsSubmitWorkToSap();
            Integer oChannel= null;
            Integer nChannel = null;
            BindCellDto bindCellDto = new BindCellDto();
            bindCellDto.setCellBarCode(barcode);
            CellUploadView cellInfo =  oMap.get(barcode);
            BindCellDto mybind = nMap.get(barcode);
            if(oMap.containsKey(barcode)){
                oChannel =  cellInfo.getChannel();
            }
            if(nMap.containsKey(barcode)){
                nChannel =  nMap.get(barcode).getChannel();
            }
            if(oChannel==null || nChannel==null && oChannel!=nChannel){
                return ResponseEntity.error(MessageFormat.format("托盘号{0},货位{1}当前电芯数据状态存在异常，原因：系统记录的通道{2}和设备上报的通道{3}不一致"
                        ,device.getTrayNo(),device.getRackCode(),oChannel,nChannel));
            }
            //只要有一个电芯个FMS一样 允许过站，并且更新电芯当前工序
            if(CellStateUtils.OK.equals(CellStateUtils.getCellStateFirst(cellInfo.getCellState())) && cellInfo.getProcessCode().equals(device.getProcessCode())){
                fmsSubmitWorkToSap.setCellBarCode(cellInfo.getCellBarCode());
                fmsSubmitWorkToSap.setLineNo(cellInfo.getLineNo());
                fmsSubmitWorkToSap.setLotNo(cellInfo.getLotNo());
                fmsSubmitWorkToSap.setOrderNo(cellInfo.getMfgOrderName());
                fmsSubmitWorkToSap.setSubState(MyConstant.FmsToMesStates.WAIT.getValue());
                fmsSubmitWorkToSap.setProcessCode(device.getProcessCode());
                fmsSubmitWorkToSap.setWipSpace(device.getDeviceNo());
                fmsSubmitWorkToSap.setWorkHour1(BigDecimal.valueOf(24));
                fmsSubmitWorkToSap.setUnit("PCS");
                fmsSubmitWorkToSap.setRackCode(device.getRackCode());
                fmsSubmitWorkToSap.setMoveType("261");
                fmsSubmitWorkToSap.setWorkSpace("4210");
                fmsSubmitWorkToSap.setCreateTime(device.getStartTime());
                fmsSubmitWorkToSap.setId(BaseUtil.getLongId());
                fmsSubmitWorkToSap.setCreateUser("WCS");
                fmsSubmitWorkToSap.setStatus(MyConstant.DistributionState.NORMAL.getValue());
                fmsSubmitWorkToSap.setCellState(Constant.CellStates.OK.getValue());
                fmsSubmitWorkToSaps.add(fmsSubmitWorkToSap);
            }
        }
        int i = 0;
        if(fmsSubmitWorkToSaps.size()>0){
            TransactionStatus transactionStatus = platformTransactionManager.getTransaction(transactionDefinition);

            i = fmsSubmitWorkToSapService.insertBatch(fmsSubmitWorkToSaps);
            if(i<=0)
            {
                platformTransactionManager.rollback(transactionStatus);
                return ResponseEntity.error("报工失败，请联系生产管理员检查电芯是否存在异常");
            }
            platformTransactionManager.commit(transactionStatus);
        }
        return ResponseEntity.success("ok");
    }
}
