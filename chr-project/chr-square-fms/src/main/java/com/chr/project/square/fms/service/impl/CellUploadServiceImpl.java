package com.chr.project.square.fms.service.impl;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.CurrentUserHolder;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.dto.*;
import com.chr.project.square.fms.dto.upload.UpdateFirstLiquidWeightDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.*;
import com.chr.project.square.fms.pojo.BindCellPo;
import com.chr.project.square.fms.pojo.CellUploadPo;
import com.chr.project.square.fms.service.*;
import com.chr.project.square.fms.vo.CellProductProcessViewVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/6/29 9:25
 * VERSION 1.0
 */
@Service
public class CellUploadServiceImpl extends BaseLongServiceImpl<CellUploadMapper, CellUpload> implements CellUploadService {
    @Autowired
    private CellUploadMapper cellUploadMapper;
    @Autowired
    private OrderInfoMapper orderInfoMapper;
    @Autowired
    private ProcessInfoMapper processInfoMapper;
    @Autowired
    private DataMigrationBarCodeService dataMigrationBarCodeService;

    @Override
    protected CellUploadMapper mapper() {
        return cellUploadMapper;
    }

    @Autowired
    private CellUploadViewMapper cellUploadViewMapper;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private LineInfoMapper lineInfoMapper;
    @Autowired
    private CellMainDataMapper cellMainDataMapper;
    @Autowired
    private ProcessFlowDetailsMapper processFlowDetailsMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private CellProductProcessViewMapper cellProductProcessViewMapper;

    @Override
    protected CellUpload defaultModel() {
        return new CellUpload();
    }

    @Autowired
    private PltInfoService pltInfoService;

    @Autowired
    private FmsSubmitWorkToSapService fmsSubmitWorkToSapService;

    @Autowired
    private TrayOrToolInfoService trayOrToolInfoService;


    @Autowired
    private DailyEfficiencyStatisticsService dailyEfficiencyStatisticsService;

    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED)
    public Result uploadCell(List<FirstCellUploadDto> firstCellUploadDtos) {
        if (firstCellUploadDtos == null || firstCellUploadDtos.size() == 0)
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        String orderTypeName = firstCellUploadDtos.get(0).getOrderTypeName();
        if (!StringUtil.isNoneEmpty(orderTypeName))
            throw new BussinessException("工单类型未下发");
        String lotNo = firstCellUploadDtos.get(0).getLotNo();
        if (!StringUtil.isNoneEmpty(lotNo))
            throw new BussinessException("批次未下发");
        List<String> lineNos = firstCellUploadDtos.stream().map(c -> c.getLineNo()).distinct().collect(Collectors.toList());
        if (lineNos.size() > 1 || lineNos.size() > 1)
            throw new BussinessException(ErrorCode.LINE_IS_ONE);
        //查询线体
        LineInfo lineInfo = lineInfoMapper.selectByLineNo(firstCellUploadDtos.get(0).getLineNo());
        if (lineInfo == null)
            throw new BussinessException(ErrorCode.ORDER_LINE_NO_ISNULL);

//        OrderInfo orderInfo= orderInfoMapper.selectByLineIdAndStatus(lineInfo.getId(),MyConstant.OrderStates.RUNNING.getValue(),MyConstant.OrderTypeName.Z002.getValue());
//        if(orderInfo==null)
//            throw new BussinessException(ErrorCode.ORDER_ISNULL);
        List<Integer> currStatus =new ArrayList<>();
        currStatus.add(MyConstant.OrderStates.DOWN.getValue());
        currStatus.add(MyConstant.OrderStates.RUNNING.getValue());
        OrderInfo orderInfo = orderInfoMapper.queryOrderNoByCurrTime(lineInfo.getId(), new Date(), orderTypeName,currStatus);
        if (orderInfo == null)
            throw new BussinessException(ErrorCode.ORDER_ISNULL);
        if (orderInfo.getStatus() != null && orderInfo.getStatus().intValue() != MyConstant.OrderStates.RUNNING.getValue() && orderInfo.getStatus().intValue() != MyConstant.OrderStates.DOWN.getValue())
            throw new BussinessException(ErrorCode.ORDER_ISNULL);
        //判断数量
        int qtyRecord = (orderInfo.getReportQty() == null ? 0 : orderInfo.getReportQty());
        int allQty = firstCellUploadDtos.size() + qtyRecord;
        if (orderInfo.getQty() == null)
            throw new BussinessException(ErrorCode.ORDER_QTY_ISNULL);
        if (allQty > orderInfo.getQty().intValue())
            throw new BussinessException(ErrorCode.ORDER_REPORTQTY_ISMAX);
        int currState = MyConstant.OrderStates.RUNNING.getValue();
        //化成段结单
        if (allQty == orderInfo.getQty().intValue()) {
            int n = orderInfoMapper.updateStatus(MyConstant.OrderStates.COMPLETE.getValue(), orderInfo.getId(), MyConstant.OrderStates.RUNNING.getValue());
            if (n <= 0)
                throw new BussinessException(MessageFormat.format("工单{0}结单失败", orderInfo.getMfgOrderName()));
            currState = MyConstant.OrderStates.COMPLETE.getValue();
        }
        //自动激活工单
        if (qtyRecord == 0) {
            int n = orderInfoMapper.updateStatus(MyConstant.OrderStates.RUNNING.getValue(), orderInfo.getId(), MyConstant.OrderStates.DOWN.getValue());
            if (n <= 0)
                throw new BussinessException(MessageFormat.format("工单{0}激活失败", orderInfo.getMfgOrderName()));
        }


        for (FirstCellUploadDto firstCellUploadDto : firstCellUploadDtos) {
            if (!StringUtil.isNoneEmpty(firstCellUploadDto.getCellBarCode())) {
                throw new BussinessException(ErrorCode.PARAMETER_NULL);
            }
            //通过工单获取到电芯型号
            CellUpload cellUpload = new CellUpload();
            CellUpload cell = cellUploadMapper.selectByCellBarCode(firstCellUploadDto.getCellBarCode());
            if (cell != null)
                throw new BussinessException(ErrorCode.CELL_ISNOTNULL);
            //获取拦截工序
            if (StringUtil.isNoneEmpty(firstCellUploadDto.getStopProcessNo())) {
                ProcessInfo processInfo = processInfoMapper.selectByProcessCode(firstCellUploadDto.getStopProcessNo());
                if (processInfo == null)
                    throw new BussinessException(ErrorCode.ORDER_STOP_PROCESS_ISNULL);
                cellUpload.setStopProcessId(processInfo.getId());
            }
            String _proceasCode = "";
            //获取初始化工序
            if (StringUtil.isNoneEmpty(firstCellUploadDto.getProcessCode())) {
                ProcessInfo initProcessInfo = processInfoMapper.selectByProcessCode(firstCellUploadDto.getProcessCode());
                if (initProcessInfo == null)
                    throw new BussinessException(ErrorCode.ORDER_STOP_PROCESS_ISNULL);
                cellUpload.setProcessId(initProcessInfo.getId());
                _proceasCode=initProcessInfo.getProcessCode();
            }
            //通过型号找到流程 并且找到开始工艺
            //获取到电芯型号
            String cellType = firstCellUploadDto.getCellType();
            Long cellTypeId =0l;
            if (!StringUtil.isNoneEmpty(cellType)) {
                cellTypeId = orderInfo.getCellTypeId();
                CellMainData cellMainData = cellMainDataMapper.selectByPrimaryKey(cellTypeId);
                cellType = cellMainData.getCellType();
            } else {
                CellMainData cellMainData = cellMainDataMapper.selectByCellType(cellType);
                if (cellMainData == null)
                    throw new BussinessException("当前未注册电芯型号" + cellType);
                cellTypeId = cellMainData.getId();
            }
            List<ProcessFlowView> processFlowViews = processFlowService.selectByCellTypeId(cellTypeId);
            if (null == processFlowViews || processFlowViews.size() == 0)
                throw new BussinessException("当前型号还未配置工艺" + cellType);
            Optional<ProcessFlowView> optional = processFlowViews.stream().filter(c -> c.getFlowSort() == 1).findFirst();//1是每个流程的开始工序,任何时候都是
            if (optional.isPresent()) {
                ProcessFlowView processFlowView = optional.get();
                cellUpload.setProcessId(processFlowView.getProcessId());
                _proceasCode=processFlowView.getProcessCode();
            }

            //跟新工单数量，已经接收的电芯数量
            int i = orderInfoMapper.updateReportQty(1, orderInfo.getId(), currState);
            if (i <= 0)
                throw new BussinessException("工单接收电芯数量更新错误数量" + orderInfo.getOrderNo());
            cellUpload.setFirstInjectWeight(firstCellUploadDto.getFirstInjectWeight());
            cellUpload.setReason(firstCellUploadDto.getReason());
            cellUpload.setCellBarCode(firstCellUploadDto.getCellBarCode());
            cellUpload.setOrderId(orderInfo.getId());
            cellUpload.setCellTypeId(orderInfo.getCellTypeId());
            cellUpload.setLineId(orderInfo.getLineId());
            cellUpload.setCellState(firstCellUploadDto.getCellState());
            cellUpload.setLotNo(firstCellUploadDto.getLotNo());
            cellUpload.setStatus(firstCellUploadDto.getCellCreateState());
            cellUpload.setLineState(Constant.LineStates.ONLINE.getValue());
            i = super.save(cellUpload);
            if (i <= 0)
                throw new BussinessException("电芯更新失败");

            //========================================================产品上线效率统计
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date dateDay = new Date();
            if(dateDay==null)
                dateDay = new Date();
            String day = dateFormat.format(dateDay);
            Long lineNo =lineInfo.getId();
            _proceasCode = "10001";//一次注液
            String processCode = _proceasCode;
            String deviceNo ="THF-FMS-ONLINE";
            //查询是否存在
            DailyEfficiencyStatistics dailyEfficiencyStatistics = dailyEfficiencyStatisticsService.selectByDayAndLineAndProcess(day,lineNo,processCode,deviceNo,Constant.CellStates.OK.getValue(),null,dateDay);
            int daily = 1;
            if(dailyEfficiencyStatistics==null){
                //创建记录
                dailyEfficiencyStatistics = new DailyEfficiencyStatistics();
                dailyEfficiencyStatistics.setCellState(Constant.CellStates.OK.getValue());
                dailyEfficiencyStatistics.setDay(day);
                dailyEfficiencyStatistics.setId(BaseUtil.getLongId());
                dailyEfficiencyStatistics.setDeviceNo(deviceNo);
                dailyEfficiencyStatistics.setProcessCode(processCode);
                dailyEfficiencyStatistics.setLineNo(lineNo);
                dailyEfficiencyStatistics.setIncrease(1);
                dailyEfficiencyStatistics.setMyDateTime(dateDay);
                dailyEfficiencyStatistics.setStatus(0);
                daily =dailyEfficiencyStatisticsService.insert(dailyEfficiencyStatistics);
            }else{
                dailyEfficiencyStatisticsService.IncreaseByDayAndLineAndProcess(1,day,lineNo,processCode,deviceNo, Constant.CellStates.OK.getValue(),null,dateDay);
            }
            //==================================================================
        }
        return Result.ok(true);
    }

    @Override
    public Page<CellUploadView> getCells(Page<CellUploadViewDto> page) {
        if (page.getRequestData() == null)
            page.setRequestData(new CellUploadViewDto());
        //拆解电芯
        CellUploadViewDto cellUploadViewDto = page.getRequestData();
        String cellBarCode = cellUploadViewDto.getCellBarCode();
        if(StringUtil.isNoneEmpty(cellBarCode)){
            String [] codes = cellBarCode.split(",");
            if(codes.length>2000)
                throw new BussinessException("查询的电芯数量不能超过2000PCS");
            if(codes.length>=1)
                cellUploadViewDto.setCellBarCodes(Arrays.asList(codes));
        }
        List<CellUploadView> lst = cellUploadViewMapper.getCells(page);
        Collections.sort(lst, new Comparator<CellUploadView>() {
            @Override
            public int compare(CellUploadView o1, CellUploadView o2) {
                if(o1.getChannel()==null || o2.getChannel()==null)
                    return 0;
                return o1.getChannel().compareTo(o2.getChannel());
            }
        });
        int count = cellUploadViewMapper.getCellsTotal(page);
        return Page.getPage(lst, count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateBatchTrayIdAndCellState(List<BindCellDto> cells) {
        int i = cellUploadMapper.updateBatchTrayIdAndCellState(cells);
        if (i <= 0)
            throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        return i;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public int updateTrayIdAndCellState(TrayOrToolInfo toolInfo, List<BindCellDto> cells) {
        PltInfo pltInfo = new PltInfo();
        pltInfo = new PltInfo();
        pltInfo.setTrayId(toolInfo.getId());
        pltInfo.setActId(BaseUtil.getLongId());
        Object oUser = CurrentUserHolder.getCurrentUser();
        String user = MyConstant.ClientSystem.LMS;
        if (oUser != null)
            user = oUser.toString();
        pltInfo.setCreateUser(user);
        pltInfo.setTrayNo(toolInfo.getTrayNo());
        pltInfo.setTrayType(toolInfo.getTrayType());
        pltInfo.setStatus(MyConstant.PltStates.BIND.getValue());
        int i = pltInfoService.save(pltInfo);
        if (i <= 0) throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE);
        for (BindCellDto bc : cells) {
            if (cellUploadMapper.updateTrayIdAndCellState(bc) <= 0)
                throw new BussinessException(ErrorCode.CELL_TRAY_UPDATE_FAILURE.code(), ErrorCode.CELL_TRAY_UPDATE_FAILURE.message() + "[" + bc.getCellBarCode() + "]当前电芯不存在或还存在组盘信息");
        }
        return 0;
    }

    @Override
    public List<CellUpload> selectByTrayId(Long trayId) {
        return cellUploadMapper.selectByTrayId(trayId);
    }

    @Override
    public List<CellUploadView> selectByTrayTrayNo(String trayNo) {
        return cellUploadViewMapper.selectByTrayTrayNo(trayNo);
    }

    @Override
    public CellUploadView selectByCellBarCode(String cellBarCode) {
        return cellUploadViewMapper.selectByCellBarCode(cellBarCode);
    }

    @Override
    public List<CellUploadView> selectByCellList(List<String> list) {
        return cellUploadViewMapper.selectByCellList(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public int updateProcessIdByBarCode(String processId, String cellBarCode) {
        return cellUploadMapper.updateProcessIdByBarCode(processId, cellBarCode);
    }

    /**
     * @param processId   需要更新的工艺
     * @param cellBarCode 需要被更新的电芯条码
     * @param cellState   需要更新的状态
     * @param processId1  //需要被更新的工艺
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public int updateProcStateByBarCode(String processId, String cellBarCode, Integer cellState, String processId1, String errorCode, String remark) {
        return cellUploadMapper.updateProcStateByBarCode(processId, cellBarCode, cellState, processId1, errorCode, remark);
    }

    @Override
    public int updateProcStateAndK1ByBarCode(BigDecimal k1, String processId, String cellBarCode, Integer cellState, String processId1, String errorCode, String remark) {
        return cellUploadMapper.updateProcStateAndK1ByBarCode(k1, processId, cellBarCode, cellState, processId1, errorCode, remark);
    }

    @Override
    public Result<CellDtsDto.CellDtsSubDto> getCellValues(CellDtsDto cellDtsDto) {
        return null;
    }

    @Override
    public Result<List<CellProductProcessViewVo>> cellValueByProcess(CellDtsDto cellDtsDto) {
        List<CellProductProcessViewVo> lst = cellProductProcessViewMapper.cellValueByProcess(cellDtsDto.getCellProcess(), cellDtsDto.getTrayCode());
        return Result.ok(lst);
    }

    @Override
    public List<TrayCellDto> selectTrayCellByTrayNo(String trayNo) {
        return cellUploadViewMapper.selectTrayCellByTrayNo(trayNo);
    }

    @Override
    public List<CellProductProcessView> selectCellProductProcess(String cellBarCode) {
        List<CellProductProcessView> productProcessViews = cellProductProcessViewMapper.selectCellProductProcess(cellBarCode);
        if (productProcessViews == null)
            return new ArrayList<CellProductProcessView>();
        List<String> processCodes = productProcessViews.stream().map(c -> c.getProcessCode()).collect(Collectors.toList());//collect(Collectors.toMap(CellProductProcessView::getProcessCode,CellProductProcessView::));
        if (processCodes == null || processCodes.size() == 0)
            return new ArrayList<CellProductProcessView>();
        List<ProcessInfo> processInfos = processInfoMapper.selectByProcessCodes(processCodes);
        if (processInfos == null) return new ArrayList<CellProductProcessView>();
        Map<String, String> processMap = processInfos.stream().collect(Collectors.toMap(ProcessInfo::getProcessCode, ProcessInfo::getProcessName, (k1, k2) -> k2));
        productProcessViews.forEach(c -> {
            if (processMap.containsKey(c.getProcessCode()))
                c.setProcessNameType(processMap.get(c.getProcessCode()));
        });
        return productProcessViews;
    }

    @Override
    public List<CellProductProcessView> selectCellProcessByCode(String cellBarCode) {
        List<CellProductProcessView> productProcessViews = cellProductProcessViewMapper.selectCellProcessByCode(cellBarCode);
        if (productProcessViews == null)
            return new ArrayList<CellProductProcessView>();
        List<String> processCodes = productProcessViews.stream().map(c -> c.getProcessCode()).collect(Collectors.toList());//collect(Collectors.toMap(CellProductProcessView::getProcessCode,CellProductProcessView::));
        List<ProcessInfo> processInfos = processInfoMapper.selectByProcessCodes(processCodes);
        if (processInfos == null) return new ArrayList<CellProductProcessView>();
        Map<String, String> processMap = processInfos.stream().collect(Collectors.toMap(ProcessInfo::getProcessCode, ProcessInfo::getProcessName, (k1, k2) -> k2));
        productProcessViews.forEach(c -> {
            if (processMap.containsKey(c.getProcessCode()))
                c.setProcessNameType(processMap.get(c.getProcessCode()));
        });
        return productProcessViews;
    }

    @Override
    public Result<List<CellUploadView>> wcsRequestSplit(String trayNo) {
        List<CellUploadView> trayCellDto = cellUploadViewMapper.selectByTrayTrayNo(trayNo);
        if (null == trayCellDto || trayCellDto.size() == 0)
            return Result.ok(false);
        return Result.ok(trayCellDto);
    }

    @Override
    public Result unBindTrayByCellBarCode(List<String> list) {
        int i = cellUploadMapper.unBindTrayByCellBarCode(list);
        if (i <= 0)
            return Result.ok(false);
        return Result.ok(i);
    }

    @Override
    public Result unBindTrayByTrayId(Long trayId) {

        int i = cellUploadMapper.unBindTrayByTrayId(trayId);
        if (i <= 0)
            return Result.ok(false);
        return Result.ok(i);
    }

    @Override
    public int manualSave(CellUpload record) {
        List<CellUpload> cellUploads = new ArrayList<>();
 /*       TrayOrToolInfo toolInfo = trayOrToolInfoService.selectByTrayNo(record.getTrayId());
        if (toolInfo == null) {
            throw new BussinessException(MessageFormat.format("当前托盘{0}在FMS不存在。", record.getTrayId()));
        }
         PltInfo pltInfo = pltInfoService.selectByTrayNo(record.getTrayId());
        if (pltInfo != null) {
            throw new BussinessException(MessageFormat.format("当前托盘{0}存在阻盘信息。", record.getTrayId()));
        }*/
        String[] cellBarCode = record.getCellBarCode().split(",");
        for (int i = 0; i < cellBarCode.length; i++) {
            CellUpload upload = new CellUpload();
            BeanUtils.copyProperties(record,upload);
            if (cellBarCode[i].length() != 24) {
                throw new BussinessException(MessageFormat.format("当前电芯条码{0}长度为{1},不属于规范电芯。", cellBarCode[i], cellBarCode[i].length()));
            }
            upload.setCellBarCode(cellBarCode[i]);
            upload.setId(BaseUtil.getLongId());
            upload.saveInit();
            upload.setStatus(Constant.CellCreateState.HAND.getValue());
            upload.setLineState(Constant.LineStates.ONLINE.getValue());
            cellUploads.add(upload);
        }

        OrderInfo orderNo = orderInfoMapper.selectByPrimaryKey(record.getOrderId());
        if (orderNo == null || orderNo.getStatus() != MyConstant.OrderStates.RUNNING.getValue()) {
            throw new BussinessException(MessageFormat.format("当前工单{0}不存在或已过期。", orderNo.getOrderNo()));
        }
        return cellUploadMapper.insertList(cellUploads);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public int updateSplitCell(BindCellPo bindCellPos) {
        if (bindCellPos == null)
            throw new BussinessException("传入电芯列表参数为空");
        List<BindCellPo.Cell> cells = bindCellPos.getCells();
        if (cells == null || cells.size() == 0)
            throw new BussinessException("传入电芯列表参数为空");
        //获取组盘信息
        PltInfo pltInfo = pltInfoService.selectByTrayNo(bindCellPos.getTrayNo());
        if (pltInfo == null)
            throw new BussinessException("当前电芯不存在组盘信息");
        for (BindCellPo.Cell po : cells) {
            if (!StringUtil.isNoneEmpty(po.getCellBarCode())
                    || !StringUtil.isNoneEmpty(po.getCellBarCode())
                    || po.getChannel() == null)
                throw new BussinessException("当前信息组存在数据为空的电芯");
            int i = cellUploadMapper.updateSplitCell(pltInfo.getTrayId(), po.getCellBarCode(), po.getChannel());
            if (i <= 0)
                throw new BussinessException("单电芯拆盘失败");
        }
        //判断当前托盘是否还存在电芯，若不存在，直接解除组盘信息
        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public int updateBindCell(BindCellPo bindCellPos) {
        if (bindCellPos == null)
            throw new BussinessException("传入电芯列表参数为空");
        List<BindCellPo.Cell> cells = bindCellPos.getCells();
        if (cells == null || cells.size() == 0)
            throw new BussinessException("传入电芯列表参数为空");
        //获取组盘信息
        PltInfo pltInfo = pltInfoService.selectByTrayNo(bindCellPos.getTrayNo());
        if (pltInfo == null)
            throw new BussinessException("当前电芯不存在组盘信息");
        for (BindCellPo.Cell po : cells) {
            if (!StringUtil.isNoneEmpty(po.getCellBarCode())
                    || !StringUtil.isNoneEmpty(po.getCellBarCode())
                    || po.getChannel() == null)
                throw new BussinessException("当前信息组存在数据为空的电芯");
            int i = cellUploadMapper.updateBindCell(pltInfo.getTrayId(), po.getCellBarCode(), po.getChannel());
            if (i <= 0)
                throw new BussinessException("单电芯拆盘失败");
        }
        return 1;
    }

    @Override
    public int batchSubLineStateByCellBarCode(List<String> list, Integer lineState, Integer lineState1) {
        int i =cellUploadMapper.batchSubLineStateByCellBarCode(list,lineState,lineState1);
        if(i<=0)
            throw new BussinessException("电芯上线状态更新失败");
        return i;
    }

    @Override
    public int updateSubLineStateByCellBarCode(String cellBarCode, Integer lineState, Integer lineState1) {
        int i =cellUploadMapper.updateSubLineStateByCellBarCode(cellBarCode,lineState,lineState1);
        if(i<=0)
            throw new BussinessException("电芯上线状态更新失败");
        return i;
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public Result changeProcessByTrayCode(String trayNo, String processId) {
        List<CellUploadView> list = cellUploadViewMapper.selectByTrayTrayNo(trayNo);
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        if(list==null || list.size()==0)
            return Result.ok(false,"当前托盘没找到电芯信息");
        List<Long> trayIds = list.stream().map(c->c.getTrayId()).distinct().collect(Collectors.toList());
        if(trayIds.size()!=1)
            return Result.ok(false,"单签托盘存在不同工艺托盘ID，可能出现数据错误，请联系系统管路员");
        List<String> processCodes = list.stream().map(c->c.getProcessId()).distinct().collect(Collectors.toList());
        if(processCodes.size()!=1)
            return Result.ok(false,"当前托盘存在不同工艺的电芯，请先调整电芯的工序后再调整托盘工序");
        List<Long> cellTypes = list.stream().map(c->c.getCellTypeId()).distinct().collect(Collectors.toList());
        if(cellTypes.size()!=1)
            return Result.ok(false,"单签托盘存在不同类型的电芯，请先调整电芯类型");
        Long cellTyped = cellTypes.get(0);
        Result<List<ProcessFlowView>>  listResult = processFlowService.getProcessFlows(cellTyped);
        if(!listResult.isSuccess())
            return Result.ok(false,"当前工序不是改电芯的工艺流程，或者工艺流程不存在");
        List<ProcessFlowView> processFlowViews = listResult.getData().stream().filter(c->processId.equals(c.getProcessId())).collect(Collectors.toList());
        if(processFlowViews==null || processFlowViews.size()==0)
            return Result.ok(false,"当前工序不是改电芯的工艺流程，或者工艺流程不存在");
         int i= cellUploadMapper.updateProcessIdByTrayId(processId,trayIds.get(0),processCodes.get(0));
         if(i<=0)
             return Result.ok(false,"工序更新失败");

        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogWithBLOBs.setOriginalMsg(list.toString());
        list = cellUploadViewMapper.selectByTrayTrayNo(trayNo);
        operationLogWithBLOBs.setTargetMsg(list.toString());
        operationLogWithBLOBs.setBizName("托盘整盘工艺变更");
        operationLogService.save(operationLogWithBLOBs);
        return Result.ok(true);
    }

    @Override
    public Result changeProcessByCellBarCode(String cellBarCode, String processId) {
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        CellUploadView cellUploadView = cellUploadViewMapper.selectByCellBarCode(cellBarCode);
        if(cellUploadView==null)
            return Result.ok(false,"当前电芯存在");
        if(StringUtil.isNoneEmpty(cellUploadView.getTrayId()))
            return Result.ok(false,"当前电芯存在托盘不可更新电芯工序");
        int i= cellUploadMapper.updateProcessIdByCellBarCode(processId,cellBarCode,cellUploadView.getProcessId());
        if(i<=0)
            return Result.ok(false,"工序更新失败");
        operationLogWithBLOBs.setOriginalMsg(cellUploadView.toString());
        cellUploadView.setProcessId(processId);
        operationLogWithBLOBs.setTargetMsg(cellUploadView.toString());
        operationLogWithBLOBs.setBizName("工艺变更");
        operationLogService.save(operationLogWithBLOBs);
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public Result updateProcessIdByTrayId(String processId,Long trayId,String processId1) throws Exception {
        int i = cellUploadMapper.updateProcessIdByTrayId(processId,trayId,processId1);
        if(i<=0)
           throw new Exception("当前电芯工序更新失败");
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int updateNormalByCellBarCode(CellResultUpdateDto cellResultUpdateDto)  {
        return cellUploadMapper.updateNormalByCellBarCode(cellResultUpdateDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int updateCellState(int cellState, List<String> list) {
        if(list==null || list.size()==0){
            throw new BussinessException("电芯条码不能为空");
        }
        if(cellState==0){
            throw new BussinessException("状态不正确");
        }
        Object userObj = CurrentUserHolder.getCurrentUser();
        String modifyUser = "DEV";
        if(userObj!=null)
            modifyUser = userObj.toString();
        List<CellUploadView> cellUploadViews = cellUploadViewMapper.selectByCellList(list);
        List<Long> trays = cellUploadViews.stream().filter(c->c.getTrayId()!=null).map(c->c.getTrayId()).collect(Collectors.toList());
        if(trays!=null && trays.size()>0)
            throw new BussinessException("当前变更的电芯中可能存在托盘信息不为空的电芯");
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setCreateUser(modifyUser);
        operationLogWithBLOBs.setOriginalMsg(JSON.toJSONString(cellUploadViews));
        operationLogWithBLOBs.setTargetMsg(JSON.toJSONString(list)+"|状态:["+cellState+"]");
        operationLogWithBLOBs.setBizName("电芯状态变更");
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogService.save(operationLogWithBLOBs);
        int i =cellUploadMapper.updateCellState(modifyUser,cellState,Constant.CellStates.CANCEL.getValue(),list);
        //电芯若是作废工艺，需要上报MES
        if( cellState==Constant.CellStates.CANCEL.getValue()){
            List<FmsSubmitWorkToSap> fmsSubmitWorkToSaps = new ArrayList<>();
            for(CellUploadView cellInfo : cellUploadViews){
                FmsSubmitWorkToSap fmsSubmitWorkToSap = new FmsSubmitWorkToSap();
                fmsSubmitWorkToSap.setCellBarCode(cellInfo.getCellBarCode());
                fmsSubmitWorkToSap.setLineNo(cellInfo.getLineNo());
                fmsSubmitWorkToSap.setLotNo(cellInfo.getLotNo());
                fmsSubmitWorkToSap.setOrderNo(cellInfo.getMfgOrderName());
                fmsSubmitWorkToSap.setSubState(MyConstant.FmsToMesStates.WAIT.getValue());
                fmsSubmitWorkToSap.setProcessCode(cellInfo.getProcessCode());
                fmsSubmitWorkToSap.setWorkHour1(BigDecimal.valueOf(24));
                fmsSubmitWorkToSap.setUnit("PCS");
                fmsSubmitWorkToSap.setMoveType("261");
                fmsSubmitWorkToSap.setWorkSpace("4210");
                fmsSubmitWorkToSap.setCreateTime(cellInfo.getStartTime());
                fmsSubmitWorkToSap.setId(BaseUtil.getLongId());
                fmsSubmitWorkToSap.setCreateUser("WCS");
                fmsSubmitWorkToSap.setStatus(MyConstant.DistributionState.NORMAL.getValue());
                fmsSubmitWorkToSap.setCellState(Constant.CellStates.NG.getValue());
                fmsSubmitWorkToSaps.add(fmsSubmitWorkToSap);
            }
            if(fmsSubmitWorkToSaps.size()>0){
                i = fmsSubmitWorkToSapService.insertBatch(fmsSubmitWorkToSaps);
                if(i<=0)
                {
                    throw new BussinessException("报工失败，请联系生产管理员检查电芯是否存在异常");
                }
            }
        }
        return i;
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int updateCellStateByNotTray(Integer cellState, List<String> list, Integer lineState) {
        if(list==null || list.size()==0){
            throw new BussinessException("电芯条码不能为空");
        }
        if(cellState==0 || cellState==null){
            throw new BussinessException("状态不正确");
        }
        Object userObj = CurrentUserHolder.getCurrentUser();
        String modifyUser = "DEV";
        if(userObj!=null)
            modifyUser = userObj.toString();
        List<CellUploadView> cellUploadViews = cellUploadViewMapper.selectByCellList(list);
        List<Long> trays = cellUploadViews.stream().filter(c->c.getTrayId()!=null).map(c->c.getTrayId()).collect(Collectors.toList());
        if(trays!=null && trays.size()>0)
            throw new BussinessException("当前变更的电芯中可能存在托盘信息不为空的电芯");
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogWithBLOBs.setCreateUser(modifyUser);
        operationLogWithBLOBs.setOriginalMsg(JSON.toJSONString(cellUploadViews));
        operationLogWithBLOBs.setTargetMsg(JSON.toJSONString(list)+"|状态:["+cellState+"]");
        operationLogWithBLOBs.setBizName("电芯状态变更");
        operationLogService.save(operationLogWithBLOBs);
        int i =  cellUploadMapper.updateCellStateByNotTray(modifyUser,cellState,Constant.CellStates.CANCEL.getValue(),list,lineState);
        if(i<=0)
            throw new BussinessException("当前变更的电芯中可能存在托盘信息不为空的电芯");

        //电芯若是作废工艺，需要上报MES
        if(cellState!=null && cellState.equals(Constant.CellStates.CANCEL.getValue())){
            List<FmsSubmitWorkToSap> fmsSubmitWorkToSaps = new ArrayList<>();
            for(CellUploadView cellInfo : cellUploadViews){
                FmsSubmitWorkToSap fmsSubmitWorkToSap = new FmsSubmitWorkToSap();
                fmsSubmitWorkToSap.setCellBarCode(cellInfo.getCellBarCode());
                fmsSubmitWorkToSap.setLineNo(cellInfo.getLineNo());
                fmsSubmitWorkToSap.setLotNo(cellInfo.getLotNo());
                fmsSubmitWorkToSap.setOrderNo(cellInfo.getMfgOrderName());
                fmsSubmitWorkToSap.setSubState(MyConstant.FmsToMesStates.WAIT.getValue());
                fmsSubmitWorkToSap.setProcessCode(cellInfo.getProcessCode());
                fmsSubmitWorkToSap.setWorkHour1(BigDecimal.valueOf(24));
                fmsSubmitWorkToSap.setUnit("PCS");
                fmsSubmitWorkToSap.setMoveType("261");
                fmsSubmitWorkToSap.setWorkSpace("4210");
                fmsSubmitWorkToSap.setCreateTime(cellInfo.getStartTime());
                fmsSubmitWorkToSap.setId(BaseUtil.getLongId());
                fmsSubmitWorkToSap.setCreateUser(modifyUser);
                fmsSubmitWorkToSap.setStatus(MyConstant.DistributionState.NORMAL.getValue());
                fmsSubmitWorkToSap.setCellState(Constant.CellStates.NG.getValue());
                fmsSubmitWorkToSaps.add(fmsSubmitWorkToSap);

                /**分发*/
                DataMigrationBarCode dataMigrationBarCode = new DataMigrationBarCode();
                dataMigrationBarCode.setCreateTime(cellInfo.getCreateTime());
                dataMigrationBarCode.setStatus(MyConstant.DataProcStates.UNFINISHED.getValue());
                dataMigrationBarCode.setCellBarCode(cellInfo.getCellBarCode());
                dataMigrationBarCode.setOfflineTime(new Date());
                dataMigrationBarCodeService.replaceSave(dataMigrationBarCode);

            }
            if(fmsSubmitWorkToSaps.size()>0){
                i = fmsSubmitWorkToSapService.insertBatch(fmsSubmitWorkToSaps);
                if(i<=0)
                {
                    throw new BussinessException("报工失败，请联系生产管理员检查电芯是否存在异常");
                }
            }
        }
        return i;
    }

    @Override
    public int updateFirstInjectWeightByCellCode(UpdateFirstLiquidWeightDto updateFirstLiquidWeightDto) {
        return cellUploadMapper.updateFirstInjectWeightByCellCode(updateFirstLiquidWeightDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteArchiveByCellBarCodes(List<String> list) {
        if(list==null || list.size()==0)
            return Result.ok(false);
        int i = cellUploadMapper.deleteArchiveByCellBarCodes(list);
        if(i<=0)
            return Result.ok(false);
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public Result singleCellSplit(String ...cellBarCode) {
        //判断当前托盘是否存在组盘信息
        Object userObj = CurrentUserHolder.getCurrentUser();
        String modifyUser = "DEV";
        if(userObj!=null)
            modifyUser = userObj.toString();
        if(cellBarCode==null || cellBarCode.length==0)
            return Result.ok(false,"传入参数不能为空!");
        List<CellUploadView> cellUploadViews = cellUploadViewMapper.selectByCellList(Arrays.asList(cellBarCode));
        List<CellUploadView> nullTray =  cellUploadViews.stream().filter(c->!StringUtil.isNoneEmpty(c.getTrayNo())).collect(Collectors.toList());
        if(nullTray!=null && nullTray.size()>0)
            return Result.ok(false,"当前电芯不存在组盘信息!");
        List<String> trayNos = cellUploadViews.stream().map(c->c.getTrayNo()).distinct().collect(Collectors.toList());
        if(trayNos.size()!=1)
            return Result.ok(false,"电芯分布在不同的托盘!");
        String trayNo = trayNos.get(0);
        //判断当前托盘要接触的电芯是否是当前多盘的最后一块电芯
        //pltInfoService.selectByTrayNo(trayNo);
        List<CellUploadView> cellUploadViewList = cellUploadViewMapper.selectByTrayTrayNo(trayNo);
        if(cellUploadViewList.size()==cellUploadViews.size())
        {
            //需要解盘的电芯是最后一盘
            int i = pltInfoService.del(cellUploadViews.get(0).getTrayId());
            if(i<=0)
                throw new BussinessException("单电芯拆盘失败");
        }
        for (CellUploadView po : cellUploadViews) {
            if (!StringUtil.isNoneEmpty(po.getCellBarCode())
                    || !StringUtil.isNoneEmpty(po.getCellBarCode())
                    || po.getChannel() == null)
                throw new BussinessException("当前信息组存在数据为空的电芯");
            int i = cellUploadMapper.updateSplitCell(po.getTrayId(), po.getCellBarCode(), po.getChannel());
            if (i <= 0)
                throw new BussinessException("单电芯拆盘失败");
        }
        //记录接触电芯的操作人员
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setCreateUser(modifyUser);
        operationLogWithBLOBs.setOriginalMsg(JSON.toJSONString(cellUploadViews));
        operationLogWithBLOBs.setBizName("单电芯解绑");
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogService.save(operationLogWithBLOBs);
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public Result updateStopProcessCodeByCellBarCodes(StopProcessDto dto) {
        if(dto==null ||!StringUtil.isNoneEmpty(dto.getCellBarCode())||!StringUtil.isNoneEmpty(dto.getReason())||!StringUtil.isNoneEmpty(dto.getStopProcessId()))
         return Result.ok(false,"传入参数不能为空！");
        Pattern p = Pattern.compile("\\s*|\t|\r|\n");
        Matcher m = p.matcher(dto.getCellBarCode());
        String barCodes = m.replaceAll("");
        String [] str = barCodes.split(";");
        List<String> cells =Arrays.asList(str);
        cells = cells.stream().distinct().collect(Collectors.toList());
        if(cells.size()>200){
            throw new BussinessException("拦截工序失败:单次数量不能操作200");
        }
        List<CellUploadView> cellUploadViews = cellUploadViewMapper.selectByCellList(cells);
        List<String> mList = cellUploadViews.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        List<String> mCells = new ArrayList<>();
        List<String> nCells = new ArrayList<>();
        cells.forEach(c->{
            if(mList.contains(c)){
                mCells.add(c);
            }else {
                nCells.add(c);
            }
        });
        if(nCells.size()>0){
            throw new BussinessException("拦截工序失败:当前有系统记录不存在的电芯,请先踢出再更新："+JSON.toJSONString(nCells));
        }
        int i = cellUploadMapper.updateStopProcessCodeByCellBarCodes(dto.getStopProcessId(),dto.getReason(),mCells);
        if(i<cells.size())
            throw new BussinessException("拦截工序失败");
        //记录接触电芯的操作人员
        //判断当前托盘是否存在组盘信息
        Object userObj = CurrentUserHolder.getCurrentUser();
        String modifyUser = "DEV";
        if(userObj!=null)
            modifyUser = userObj.toString();
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setCreateUser(modifyUser);
        operationLogWithBLOBs.setTargetMsg(JSON.toJSONString(dto));
        operationLogWithBLOBs.setBizName("拦截电芯");
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogService.save(operationLogWithBLOBs);
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public Result cancelStopProcessCodeByCellBarCodes(String dto) {
        if(!StringUtil.isNoneEmpty(dto))
            return Result.ok(false,"参数不能为空");
        Pattern p = Pattern.compile("\\s*|\t|\r|\n");
        Matcher m = p.matcher(dto);
        String barCodes = m.replaceAll("");
        String [] list = barCodes.split(";");
        if(list.length>100)
            return Result.ok(false,"每次最多允许取消100个电芯拦截");
        List<String> cells = Arrays.asList(list);
        cells = cells.stream().distinct().collect(Collectors.toList());
        List<CellUploadView> orgCells = cellUploadViewMapper.selectByCellList(cells);

        /**当前电芯系统不存在返回*/
        List<String> mList = orgCells.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        List<String> mCells = new ArrayList<>();
        List<String> nCells = new ArrayList<>();
        cells.forEach(c->{
            if(mList.contains(c)){
                mCells.add(c);
            }else {
                nCells.add(c);
            }
        });
        if(nCells.size()>0){
            throw new BussinessException("拦截工序失败:当前有系统记录不存在的电芯,请先踢出再更新："+JSON.toJSONString(nCells));
        }
        List<String> isNulls =  orgCells.stream().filter(c->!StringUtil.isNoneEmpty(c.getStopProcessId())).map(c->c.getCellBarCode()).collect(Collectors.toList());
        if(isNulls.size()>0)
            return Result.ok(false,MessageFormat.format("有存在不需要拦截的电芯{0}",JSON.toJSONString(isNulls)));
        List<String> stopPrc =  orgCells.stream().map(c->c.getStopProcessCode()).distinct().collect(Collectors.toList());
        if(stopPrc.size()>1)
            return Result.ok(false,MessageFormat.format("存在多个拦截工序{0}",JSON.toJSONString(stopPrc)));
        int i = cellUploadMapper.updateStopProcessCodeByCellBarCodes(null,null,cells);
        if(i<cells.size())
            throw new BussinessException("取消拦截失败");
        Object userObj = CurrentUserHolder.getCurrentUser();
        String modifyUser = "DEV";
        if(userObj!=null)
            modifyUser = userObj.toString();
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setCreateUser(modifyUser);
        operationLogWithBLOBs.setOriginalMsg(orgCells.toString());
        operationLogWithBLOBs.setTargetMsg(JSON.toJSONString(cells));
        operationLogWithBLOBs.setBizName("取消拦截电芯");
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogService.save(operationLogWithBLOBs);
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public Result updateLineOrderTypeByCellBarCodes(UpdateCellLineOrderType dto) {
        if(dto==null ||!StringUtil.isNoneEmpty(dto.getCellBarCode())||
                !StringUtil.isNoneEmpty(dto.getCellTypeId())||
                !StringUtil.isNoneEmpty(dto.getOrderId())||
                !StringUtil.isNoneEmpty(dto.getLineId()))
            return Result.ok(false,"传入参数不能为空！");
        Pattern p = Pattern.compile("\\s*|\t|\r|\n");
        Matcher m = p.matcher(dto.getCellBarCode());
        String barCodes = m.replaceAll("");
        String [] str = barCodes.split(";");
        List<String> cells =Arrays.asList(str);
        cells = cells.stream().distinct().collect(Collectors.toList());
        if(cells.size()>200){
            throw new BussinessException("修改电芯信息失败:单次数量不能操作200");
        }
        List<CellUploadView> cellUploadViews = cellUploadViewMapper.selectByCellList(cells);
        List<String> mList = cellUploadViews.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        List<String> mCells = new ArrayList<>();
        List<String> nCells = new ArrayList<>();
        cells.forEach(c->{
            if(mList.contains(c)){
                mCells.add(c);
            }else {
                nCells.add(c);
            }
        });
        if(nCells.size()>0){
            throw new BussinessException("修改电芯信息失败:当前有系统记录不存在的电芯,请先踢出再更新："+JSON.toJSONString(nCells));
        }
        int i = cellUploadMapper.updateLineOrderTypeByCellBarCodes(dto.getLineId(),dto.getCellTypeId(),dto.getOrderId(),mCells);
        if(i<cells.size())
            throw new BussinessException("修改电芯信息失败");
        //记录接触电芯的操作人员
        //判断当前托盘是否存在组盘信息
        Object userObj = CurrentUserHolder.getCurrentUser();
        String modifyUser = "DEV";
        if(userObj!=null)
            modifyUser = userObj.toString();
        List<Map<String,Object>> OriginalMsgList = new ArrayList<>();
        cellUploadViews.forEach(item -> {
            Map<String,Object> map = new HashMap<>();
            map.put("cellBarCode", item.getCellBarCode());
            map.put("cellTypeId", item.getCellTypeId());
            map.put("lineId", item.getLineId());
            map.put("orderId", item.getOrderId());
            OriginalMsgList.add(map);
        });
        OperationLogWithBLOBs operationLogWithBLOBs = new OperationLogWithBLOBs();
        operationLogWithBLOBs.saveInit();
        operationLogWithBLOBs.setCreateUser(modifyUser);
        operationLogWithBLOBs.setOriginalMsg(JSON.toJSONString(OriginalMsgList));
        operationLogWithBLOBs.setTargetMsg(JSON.toJSONString(dto));
        operationLogWithBLOBs.setBizName("修改电芯信息");
        operationLogWithBLOBs.setId(BaseUtil.getUUID());
        operationLogService.save(operationLogWithBLOBs);
        return Result.ok(true);
    }

    @Override
    public List<ScanCellBarCodeInfo> selectScanCellBarCode(String cellBarCode) {
        return cellProductProcessViewMapper.selectScanCellBarCode(cellBarCode);
    }

    @Override
    public int batchUpdateProcess(String processId, List<String> list, String origin_processId) {
        return cellUploadMapper.batchUpdateProcess(processId,list,origin_processId);
    }

    @Override
    public List<CellUploadPo> selectCellStateByTrayId(Long trayId) {
        return cellUploadViewMapper.selectCellStateByTrayId(trayId);
    }

    @Override
    public List<CellUploadPo> selectCellStateByCells(List<String> list) {
        return cellUploadViewMapper.selectCellStateByCells(list);
    }
}
