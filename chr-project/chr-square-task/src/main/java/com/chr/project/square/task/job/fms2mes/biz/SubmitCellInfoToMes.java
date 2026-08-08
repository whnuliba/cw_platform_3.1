package com.chr.project.square.task.job.fms2mes.biz;

import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.FmsSubmitWorkToSap;
import com.chr.project.square.fms.entity.OrderInfo;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.FmsSubmitWorkToSapService;
import com.chr.project.square.fms.service.OrderInfoService;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.common.RequestMesUtils;
import com.chr.project.square.tomes.pojo.Fms2MesToSubmitCellsPo;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;

import java.text.MessageFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 向MES报工
 * 1.查询fmsSubmitWorkToSap出未处理的工单 sql :select OrderNo from FmsSubmitWorkToSap where FmsSubmitWorkToSap.SubState = #{subState,jdbcType=INTEGER}
 * 2.
 */
public class SubmitCellInfoToMes extends TaskJob {
    private static String PKG_SUBMIT_PROCESS_CODE = "H9003";
    @Autowired
    private FmsSubmitWorkToSapService fmsSubmitWorkToSapService;
    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private RequestMesUtils requestMesUtils;
    @Autowired
    public RedisClientService redisClientService;
    //    @Autowired
//    private PlatformTransactionManager platformTransactionManager;
//    @Autowired
//    private TransactionDefinition transactionDefinition;
    @Autowired
    private CellUploadService cellUploadService;

    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {
        //获取可上报的工单
        List<String> orders = fmsSubmitWorkToSapService.selectOrderNo(MyConstant.DistributionState.UNTREATED.getValue());
        if (orders == null || orders.size() == 0)
            return;
        String orderNo = orders.get(0);
        OrderInfo orderInfo = orderInfoService.selectByMfgOrderName(orderNo);
        if (orderInfo == null)
            LogUtils.getInstance(SubmitCellInfoToMes.class).error(MessageFormat.format("工单{0}在系统不存在，可能被人工删除了", orderNo));
        //获取电芯
        List<FmsSubmitWorkToSap> subFms = fmsSubmitWorkToSapService.selectBySubState(orderNo, MyConstant.DistributionState.UNTREATED.getValue());
        List<String> okCells = subFms.stream().filter(c -> c.getCellState() == Constant.CellStates.OK.getValue()).map(c -> c.getCellBarCode()).collect(Collectors.toList());
        List<String> cancelCells = subFms.stream().filter(c -> c.getCellState() == Constant.CellStates.CANCEL.getValue()).map(c -> c.getCellBarCode()).collect(Collectors.toList());
        String processCode = subFms.get(0).getProcessCode();
        Fms2MesToSubmitCellsPo fms2MesToSubmitCellsPo_Ok = new Fms2MesToSubmitCellsPo();
        fms2MesToSubmitCellsPo_Ok.setMfgOrderName(orderNo);
        fms2MesToSubmitCellsPo_Ok.setContainerNames(okCells);
        fms2MesToSubmitCellsPo_Ok.setProductName(orderInfo.getProductName());
        fms2MesToSubmitCellsPo_Ok.setIsSyncSAP(0);
        fms2MesToSubmitCellsPo_Ok.setStatus(1);
        fms2MesToSubmitCellsPo_Ok.setReportDate(new Date());
        Fms2MesToSubmitCellsPo fms2MesToSubmitCellsPo_NG = null;
        if (cancelCells != null && cancelCells.size() > 0) {
            fms2MesToSubmitCellsPo_NG = new Fms2MesToSubmitCellsPo();
            fms2MesToSubmitCellsPo_NG.setMfgOrderName(orderNo);
            fms2MesToSubmitCellsPo_NG.setContainerNames(cancelCells);
            fms2MesToSubmitCellsPo_NG.setProductName(orderInfo.getProductName());
            fms2MesToSubmitCellsPo_NG.setIsSyncSAP(0);
            fms2MesToSubmitCellsPo_NG.setStatus(0);
            fms2MesToSubmitCellsPo_NG.setReportDate(new Date());
        }
        Result result = requestMesUtils.request(getUrl(), fms2MesToSubmitCellsPo_Ok);
        String msg = "";
        if (result.isSuccess()) {
            fmsSubmitWorkToSapService.updateSubByCells(MyConstant.DistributionState.COMPLETE.getValue(), okCells);
        } else {
            msg = result.getMessage();
            if (msg != null && msg.length() > 500)
                msg = msg.substring(0, 500);
            fmsSubmitWorkToSapService.updateStatusByCells(MyConstant.DistributionState.EXP.getValue(), msg, okCells);
        }
        if (fms2MesToSubmitCellsPo_Ok != null) {
            if (PKG_SUBMIT_PROCESS_CODE.equals(processCode)) {
                cellUploadService.batchSubLineStateByCellBarCode(okCells, Constant.LineStates.PKG_SUBMIT.getValue(), Constant.LineStates.OFFLINE.getValue());
            } else {
                cellUploadService.batchSubLineStateByCellBarCode(okCells, Constant.LineStates.FMS_SUBMIT.getValue(), Constant.LineStates.ONLINE.getValue());
            }
        }
        if (fms2MesToSubmitCellsPo_NG != null) {
            result = requestMesUtils.request(getUrl(), fms2MesToSubmitCellsPo_NG);
            if (result.isSuccess()) {
                fmsSubmitWorkToSapService.updateSubByCells(MyConstant.DistributionState.COMPLETE.getValue(), cancelCells);
            } else {
                msg = result.getMessage();
                if (msg != null && msg.length() > 500)
                    msg = msg.substring(0, 500);
                fmsSubmitWorkToSapService.updateStatusByCells(MyConstant.DistributionState.EXP.getValue(), msg, cancelCells);
            }
            cellUploadService.batchSubLineStateByCellBarCode(okCells, Constant.LineStates.PKG_SUBMIT.getValue(), Constant.LineStates.OFFLINE.getValue());
           /* if(PKG_SUBMIT_PROCESS_CODE.equals(processCode)){
                cellUploadService.batchSubLineStateByCellBarCode(okCells, Constant.LineStates.PKG_SUBMIT.getValue(),Constant.LineStates.OFFLINE.getValue());
            }else{
                cellUploadService.batchSubLineStateByCellBarCode(okCells, Constant.LineStates.FMS_SUBMIT.getValue(),Constant.LineStates.ONLINE.getValue());
            }*/
        }
    }

    public String getPathCode() {
        return MesConstant.FMS2MESKey.SUBMIT_CELL_TO_SAP.getValue();
    }

    private String getUrl() {
        String code = getPathCode();
        String key = Constant.SYS_PARAMS_PREFIX + MesConstant.KEY_PREFIX + code;
        Object path = redisClientService.get(key);
        if (path != null)
            return path.toString();
        //是查库还是查换成，在此确定
        return "";
    }
}
