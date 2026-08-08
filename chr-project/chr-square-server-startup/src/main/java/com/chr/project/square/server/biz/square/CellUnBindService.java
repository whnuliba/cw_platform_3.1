package com.chr.project.square.server.biz.square;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.SplitPltApplyDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.entity.SplitPltApply;
import com.chr.project.square.fms.entity.TrayOrToolInfo;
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
 * ClassName CellUnBindService
 * Description 电芯解绑,有物流告诉FMS,当前的组盘信息需要解绑
 * Create by 王浩
 * Date 2021/9/8 10:47
 * 1.根据托盘号查询组盘信息
 * 2.如果存在不存在组盘信息，再去根据托盘号查询工装（需要存在工装信息），再去根据托盘号查询电池信息（电池信息为空的话直接返回成功，电池信息不为空，进行步骤4）
 * 3.如果存在组盘信息，增加拆盘记录，删除组盘信息，进行步骤4
 * 4.更新电池信息 TrayId=NULL,Channel=NULL
 * 5.异步发送MES拆盘信息
 *
 */
public class CellUnBindService extends AbstractDeviceParse<SplitPltApplyDto> {
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private CellUploadService cellUploadService;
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
    protected ResponseEntity<Object> execute(SplitPltApplyDto device) {
        if(!StringUtil.isNoneEmpty(device.getTrayNo()))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        PltInfo pltInfo = pltInfoService.selectByTrayNo(device.getTrayNo());
        if(pltInfo==null) {
           TrayOrToolInfo toolInfo = trayOrToolInfoService.selectByTrayNo(device.getTrayNo());
           if(toolInfo==null)
               return ResponseEntity.error(MessageFormat.format("当前系统不存在该托盘{0}信息，请确认是否已经维护托盘基础数据",device.getTrayNo()));
        }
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
        List<CellChannelPo> cellChannelPos = cellUploadViews.stream().map(c->{
            CellChannelPo po = new CellChannelPo();
            po.setCell(c.getCellBarCode());
            po.setCh(c.getChannel());
            po.setPc(c.getProcessCode());
            return po;
        }).collect(Collectors.toList());
        TransactionStatus transactionStatus = platformTransactionManager.getTransaction(transactionDefinition);
        int i = 0;
        try{
            if(pltInfo!=null)
            {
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
        //开启手工事务
        return ResponseEntity.success("ok");
    }
}
