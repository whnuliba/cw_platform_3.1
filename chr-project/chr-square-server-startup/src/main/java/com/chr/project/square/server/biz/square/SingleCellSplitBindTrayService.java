package com.chr.project.square.server.biz.square;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.entity.SplitPltApply;
import com.chr.project.square.fms.entity.TrayOrToolInfo;
import com.chr.project.square.fms.pojo.BindCellPo;
import com.chr.project.square.fms.pojo.CellChannelPo;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.SplitPltApplyService;
import com.chr.project.square.fms.service.TrayOrToolInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.service.BizService;
import com.chr.project.square.tomes.pojo.Fms2MesSplitInfoPo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 单电芯拆组盘
 *
 */
public class SingleCellSplitBindTrayService extends AbstractDeviceParse<BindCellPo> {
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private TrayOrToolInfoService trayOrToolInfoService;
    @Autowired
    private PlatformTransactionManager platformTransactionManager;
    @Autowired
    private TransactionDefinition transactionDefinition;
    @Autowired
    private SplitPltApplyService splitPltApplyService;
    @Autowired
    private BizService BizService;
    @Override
    protected ResponseEntity<Object> execute(BindCellPo device) {
        if(device==null || device.getState()==null || !StringUtil.isNoneEmpty(device.getTrayNo()))
            return ResponseEntity.error("电芯数据为空,状态0组盘，1拆盘,2整框拆盘");
        int i = 0;
        PltInfo pltInfo = pltInfoService.selectByTrayNo(device.getTrayNo());
        if(pltInfo==null) {
            TrayOrToolInfo toolInfo = trayOrToolInfoService.selectByTrayNo(device.getTrayNo());
            if(toolInfo==null)
                return ResponseEntity.error(MessageFormat.format("当前系统不存在该托盘{0}信息，请确认是否已经维护托盘基础数据",device.getTrayNo()));
        }
        if(device.getState()== MyConstant.PltStates.BIND.getValue())
           i=cellUploadService.updateBindCell(device);
        else if(device.getState()== MyConstant.PltStates.SPLIT.getValue()){
            List<String> list = device.getCells().stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
            List<CellUploadView> cellUploadViews = cellUploadService.selectByCellList(list);
            i= cellUploadService.updateSplitCell(device);
            if(pltInfo!=null){
                List<CellChannelPo> cellChannelPos =   cellUploadViews.stream().map(c->{
                    CellChannelPo po = new CellChannelPo();
                    po.setCell(c.getCellBarCode());
                    po.setCh(c.getChannel());
                    po.setPc(c.getProcessCode());
                    return po;
                }).collect(Collectors.toList());
                SplitPltApply splitPltApply = new SplitPltApply();
                splitPltApply.saveInit();
                splitPltApply.setId(BaseUtil.getLongId());
                splitPltApply.setTrayNo(device.getTrayNo());
                splitPltApply.setActId(pltInfo.getActId());
                splitPltApply.setTrayId(pltInfo.getTrayId());
                splitPltApply.setDeviceNo(device.getDeviceNo());
                splitPltApply.setContent(JSON.toJSONString(cellChannelPos));
                splitPltApply.setStatus(Constant.TaskSplitStates.UNSPLIT.getValue());//未上报MES
                i =splitPltApplyService.save(splitPltApply);
                if(i<0)
                    return ResponseEntity.error(MessageFormat.format("当前托盘{0}解绑失败,上报MES解绑记录异常",device.getTrayNo()));
            }
        }
        else if(device.getState()== MyConstant.PltStates.ALL_SPLIT.getValue()){
            //若组盘和电芯记录的托盘不一致，报错
            List<CellUploadView> cellUploadViews = cellUploadService.selectByTrayTrayNo(device.getTrayNo());
            if(pltInfo==null && cellUploadViews==null){
                return ResponseEntity.success("ok");
            }
            Fms2MesSplitInfoPo fms2MesSplitInfoPo = new Fms2MesSplitInfoPo();
            List<Fms2MesSplitInfoPo.Cells> cells = new ArrayList<>();
            fms2MesSplitInfoPo.setContainerNameList(cells);
            if(cellUploadViews.size()>0){
                fms2MesSplitInfoPo.setMfgLineName(cellUploadViews.get(0).getLineNo());
                fms2MesSplitInfoPo.setTrayName(device.getTrayNo());
                cellUploadViews.forEach(c->{
                    Fms2MesSplitInfoPo.Cells _cells = new Fms2MesSplitInfoPo.Cells();
                    _cells.setContainerName(c.getCellBarCode());
                    _cells.setContainerLocation(c.getChannel());
                    cells.add(_cells);
                });

            }
            TransactionStatus transactionStatus = platformTransactionManager.getTransaction(transactionDefinition);
            try{
                if(pltInfo!=null)
                {
                    List<CellChannelPo> cellChannelPos = cellUploadViews.stream().map(c->{
                        CellChannelPo po = new CellChannelPo();
                        po.setCell(c.getCellBarCode());
                        po.setCh(c.getChannel());
                        po.setPc(c.getProcessCode());
                        return po;
                    }).collect(Collectors.toList());
                    SplitPltApply splitPltApply = new SplitPltApply();
                    splitPltApply.saveInit();
                    splitPltApply.setId(BaseUtil.getLongId());
                    splitPltApply.setTrayNo(device.getTrayNo());
                    splitPltApply.setActId(pltInfo.getActId());
                    splitPltApply.setTrayId(pltInfo.getTrayId());
                    splitPltApply.setDeviceNo(device.getDeviceNo());
                    splitPltApply.setContent(JSON.toJSONString(cellChannelPos));
                    splitPltApply.setStatus(Constant.TaskSplitStates.UNSPLIT.getValue());//未上报MES
                    i =splitPltApplyService.save(splitPltApply);
                    if(i<0)
                        return ResponseEntity.error(MessageFormat.format("当前托盘{0}解绑失败,上报MES解绑记录异常",device.getTrayNo()));
                    i = pltInfoService.del(pltInfo.getId());
                    if(i<=0)
                    {
                        platformTransactionManager.rollback(transactionStatus);
                        return ResponseEntity.error(MessageFormat.format("当前托盘{0}解绑失败",device.getTrayNo()));
                    }
                }
                if(cellUploadViews!=null && cellUploadViews.size()>0){
                    Long trayId = cellUploadViews.get(0).getTrayId();
                    Result result = cellUploadService.unBindTrayByTrayId(trayId);
                    if(!result.isSuccess()){
                        platformTransactionManager.rollback(transactionStatus);
                        return ResponseEntity.error(MessageFormat.format("当前托盘{0}解绑失败",device.getTrayNo()));
                    }
                }

                //解绑后通知MES
                //记录托盘到申请解绑历史
                platformTransactionManager.commit(transactionStatus);
            }catch (Exception ex){
                platformTransactionManager.rollback(transactionStatus);
                return ResponseEntity.error(MessageFormat.format("当前托盘{0}解绑失败{1}",device.getTrayNo(),ex.getMessage()));
            }
            //发送数据到MES，采用异步线程处理，失败就失败
            BizService.sendSplitMes(fms2MesSplitInfoPo);
        }
        else return ResponseEntity.error("当前状态不是拆组盘状态0组盘，1拆盘");
        return ResponseEntity.success(i);
    }
}
