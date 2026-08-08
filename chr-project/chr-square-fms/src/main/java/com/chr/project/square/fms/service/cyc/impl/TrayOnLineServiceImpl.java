package com.chr.project.square.fms.service.cyc.impl;

import com.chr.base.BaseUtil;
import com.chr.common.Constant;
import com.chr.common.CurrentUserHolder;
import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.*;
import com.chr.project.square.fms.pojo.TrayCellPo;
import com.chr.project.square.fms.pojo.UpdatePltBindPo;
import com.chr.project.square.fms.pojo.UploadCellPo;
import com.chr.project.square.fms.pojo.wms.TrayBindPo;
import com.chr.project.square.fms.service.OrderNoGeneratorService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.fms.service.TrayOrToolInfoService;
import com.chr.project.square.fms.service.cyc.TrayOnLineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @Class TrayOnLineServiceImpl
 * @author: wanghao
 * @Date:2022/3/14 12:48
 * @Version 1.0
 */
@Service
public class TrayOnLineServiceImpl implements TrayOnLineService {
    private static final String TRAY_CONTAINER_LOCK="TRAY_CONTAINER_LOCK";
    private static final int TRAY_CONTAINER_NO_LEN=6;
    private static final String TRAY_CONTAINER_NO="TRAY_CONTAINER_NO";
    @Autowired
    private LineInfoMapper lineInfoMapper;
    @Autowired
    private CellMainDataMapper cellMainDataMapper;
    @Autowired
    private TrayOrToolInfoService trayOrToolInfoService;
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private CellUploadMapper cellUploadMapper;
    @Autowired
    private CellAttributeMapper cellAttributeMapper;
    @Autowired
    private OrderNoGeneratorService orderNoGeneratorService;
    @Autowired
    private PalletContainerMapper palletContainerMapper;

    @Autowired
    private ProcessInfoMapper processInfoMapper;
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    @Override
    public Result<Object> cellOnLine(TrayCellPo tray) {
         if(!StringUtil.isNoneEmpty(tray.getTrayNo()))
             throw new BussinessException("tray is empty");

        TrayOrToolInfo toolInfo = trayOrToolInfoService.selectByTrayNo(tray.getTrayNo());
        if(toolInfo==null)
            throw new BussinessException("The tray not registered");

        PltInfo pltInfo =pltInfoService.selectByTrayNo(toolInfo.getTrayNo());
        if(pltInfo!=null)
            throw new BussinessException("The tray is already in use");
        //获取线体，获取型号
         if(!StringUtil.isNoneEmpty(tray.getCellType())||!StringUtil.isNoneEmpty(tray.getLineNo()))
             throw new BussinessException("Line Or Cell Type Is Empty,Please check the");
        //查询线体
        LineInfo lineInfo = lineInfoMapper.selectByLineNo(tray.getLineNo());
        if (lineInfo == null)
            throw new BussinessException(ErrorCode.ORDER_LINE_NO_ISNULL);

        CellMainData cellMainData = cellMainDataMapper.selectByCellType(tray.getCellType());
        if (cellMainData == null)
            throw new BussinessException("The current cell model is not registered :=>" + tray.getCellType());

        //圆柱系统暂时不考虑工单建设
        final List<UploadCellPo> cells = new ArrayList<>();
        final List<CellAttribute> cellAttrs = new ArrayList<>();

        if(tray.getCells()==null || tray.getCells().size()==0)
            throw new BussinessException("cell collection is empty");
        //获取初始化工序
        String processId = "";
        //检查工艺流程是否已经配置
        List<ProcessFlowView> processFlowViews = processFlowService.selectByCellTypeId(cellMainData.getId());
        if (null == processFlowViews || processFlowViews.size() == 0)
            throw new BussinessException("当前型号还未配置工艺" + cellMainData.getCellType());
        Optional<ProcessFlowView> optional = processFlowViews.stream().filter(c -> c.getFlowSort() == 1).findFirst();//1是每个流程的开始工序,任何时候都是
        if (optional.isPresent()) {
            ProcessFlowView processFlowView = optional.get();
            processId =processFlowView.getProcessId();
        }
        if (StringUtil.isNoneEmpty(tray.getProcessCode())) {
            ProcessInfo initProcessInfo = processInfoMapper.selectByProcessCode(tray.getProcessCode());
            if (initProcessInfo == null)
                throw new BussinessException(ErrorCode.ORDER_STOP_PROCESS_ISNULL);
            processId = initProcessInfo.getId();
        }
        final String initProcessId =processId;
        //获取托盘信息
        Long actId = BaseUtil.getLongId();
        PltInfo plt = new PltInfo();
        plt.setId(BaseUtil.getLongId());
        plt.setTrayId(toolInfo.getId());
        plt.setTrayType(toolInfo.getTrayType());
        plt.setCreateTime(new Date());
        plt.setTrayNo(toolInfo.getTrayNo());
        plt.setLoadState(Constant.PltLoadStates.UNFULL.getValue());
        plt.setOnTime(new Date());
        plt.setCreateUser("#");
        plt.setProcessId(initProcessId);
        plt.setLotNo(tray.getLotNo());
        plt.setLineNo(tray.getLineNo());
        plt.setCellTypeId(cellMainData.getId());
        plt.setActId(actId); //电芯托盘生命周期激活ID，不可变
        plt.setStatus(MyConstant.PltStatus.OK.getValue());
        tray.getCells().forEach(item->{
            if(StringUtil.isNoneEmpty(item.getCellBarCode())|| item.getChannel()==0)
                throw new BussinessException("Cell Code is Empty or Channel is 0");
            UploadCellPo uploadCellPo = new UploadCellPo();
            Long id =BaseUtil.getLongId();
            uploadCellPo.setId(id);
            uploadCellPo.setStartTime(tray.getCreateTime());
            uploadCellPo.setCellState(item.getCellState());
            uploadCellPo.setCellBarCode(item.getCellBarCode());
            uploadCellPo.setLineId(lineInfo.getId());
            uploadCellPo.setLineState(Constant.LineStates.ONLINE.getValue());
            uploadCellPo.setCellTypeId(cellMainData.getId());
            uploadCellPo.setChannel(item.getChannel());
            uploadCellPo.setCreateUser("#");
            uploadCellPo.setCreateTime(new Date());
            uploadCellPo.setTrayId(toolInfo.getId());
            uploadCellPo.setProcessId(initProcessId);
            uploadCellPo.setActId(actId);
            //电芯扩展属性
            CellAttribute cellAttribute = new CellAttribute();
            cellAttribute.setId(id);
            cellAttribute.setCellBarCode(item.getCellBarCode());
            cellAttribute.setLotAttr1(item.getLotAttr1());
            cellAttribute.setLotAttr2(item.getLotAttr2());
            cellAttribute.setLotAttr3(item.getLotAttr3());
            cellAttribute.setLotAttr4(item.getLotAttr4());
            cells.add(uploadCellPo);
            cellAttrs.add(cellAttribute);
        });
        int c = pltInfoService.insert(plt);
        if(c<=0){
           throw new BussinessException("托盘信息保存失败");
        }
        c = cellUploadMapper.batchInsert(cells);
        if(c!=cells.size())
            throw new BussinessException("保存电芯信息失败");
        c=cellAttributeMapper.batchInsert(cellAttrs);
        if(c!=cellAttrs.size())
            throw new BussinessException("保存电芯信息失败");
        return Result.ok("ok");
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public Result<Object> trayBind(TrayBindPo trayBindPo) {
        if(trayBindPo.getTrays()==null || trayBindPo.getTrays().size()==0)
            throw new BussinessException("绑定托盘时传入托盘为空");
        //获取内部容器号
        Result<String> result = orderNoGeneratorService.generatorNo(TRAY_CONTAINER_NO,null,TRAY_CONTAINER_NO_LEN,TRAY_CONTAINER_LOCK);
        if(!result.isSuccess())
            return Result.ok(false,result.getMessage());
       final String ctnNo= result.getData();
        //创建容器
        PalletContainer palletContainer = new PalletContainer();
        final Long ctnId = BaseUtil.getLongId();
        palletContainer.setCtnNo(ctnNo);
        palletContainer.setExtCtnNo(trayBindPo.getExtCtnNo());
        palletContainer.setId(ctnId);
        palletContainer.setOnTime(trayBindPo.getCreateTime());
        palletContainer.setCreateTime(new Date());
        Object usero =CurrentUserHolder.getCurrentUser();
         String user = "#";
        if(usero!=null)
            user = usero.toString();
        final String constUser = user;
        palletContainer.setCreateUser(user);
        trayBindPo.getTrays().forEach(c->{
            if(!StringUtil.isNoneEmpty(c.getTrayNo()))
                throw new BussinessException("传入托盘参数为空");
            UpdatePltBindPo updatePltBindPo = new UpdatePltBindPo();
            updatePltBindPo.setCtnId(ctnId);
            updatePltBindPo.setLayer(c.getLayer());
            updatePltBindPo.setLastModifyTime(new Date());
            updatePltBindPo.setLastModifyUser(constUser);
            updatePltBindPo.setTrayNo(c.getTrayNo());
            int i = pltInfoService.updatePltByTrayNo(updatePltBindPo);
            if(i<=0)
                throw new BussinessException("托盘绑定失败:"+c.getTrayNo());
        });
        int i = palletContainerMapper.insert(palletContainer);
        if(i<=0)
            throw new BussinessException("托盘绑定失败");
        return Result.ok("ok");
    }
}
