package com.chr.project.square.fms.service.impl;

import com.alibaba.fastjson.JSON;
import com.chr.base.BaseLongServiceImpl;
import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.MyObjectUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.dto.HandleBindCellDto;
import com.chr.project.square.fms.dto.PltInfoDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.mapper.PltInfoMapper;
import com.chr.project.square.fms.mapper.PltInfoViewMapper;
import com.chr.project.square.fms.mapper.SplitPltApplyMapper;
import com.chr.project.square.fms.pojo.CellChannelPo;
import com.chr.project.square.fms.pojo.UpdatePltBindPo;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.FmsToMesInterService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.TrayOrToolInfoService;
import com.chr.project.square.tomes.common.MesConstant;
import com.chr.project.square.tomes.pojo.Fms2MesSplitInfoPo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ClassName PltInfoServiceImpl
 * Description
 * Create by 王浩
 * Date 2021/7/1 9:43
 */
@Service
public class PltInfoServiceImpl  extends BaseLongServiceImpl<PltInfoMapper, PltInfo> implements PltInfoService {
    @Autowired
    private PltInfoMapper pltInfoMapper;
    @Autowired
    private PltInfoViewMapper pltInfoViewMapper;
    @Autowired
    private TrayOrToolInfoService trayOrToolInfoService;
    @Autowired
    private CellUploadService cellUploadService;
    @Autowired
    private SplitPltApplyMapper splitPltApplyMapper;
    @Autowired
    public FmsToMesInterService fmsToMesInterService;
    @Override
    protected PltInfoMapper mapper() {
        return pltInfoMapper;
    }
    @Override
    protected PltInfo defaultModel() {
        return new PltInfo();
    }

    @Override
    public PltInfo selectByTrayId(Long trayId) {
        return pltInfoMapper.selectByTrayId(trayId);
    }

    @Override
    public Page<PltInfoView> getPlts(Page<PltInfoView> data) {
        if(data.getRequestData()==null)
            data.setRequestData(new PltInfoView());
        List<PltInfoView> lst =pltInfoViewMapper.getPlts(data);
        int count = pltInfoViewMapper.getPltTotal(data);
        return Page.getPage(lst,count);
    }

    @Override
    public PltInfo selectByTrayNo(String trayNo) {
        return pltInfoMapper.selectByTrayNo(trayNo);
    }

    @Override
    public int updateStatusByTrayNo(int status1, int status, String trayNo) {
        return pltInfoMapper.updateStatusByTrayNo(status1,status,trayNo);
    }

    @Override
    public PltInfoDto selectPltInfoByToolNo(String trayNo) {
        return pltInfoMapper.selectPltInfoByToolNo(trayNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_COMMITTED)
    public Result handleBindCell(HandleBindCellDto handleBindCellDto) {
        if(!StringUtil.isNoneEmpty(handleBindCellDto.getTrayNo()))
            throw new BussinessException("上传条码不能为空");
        TrayOrToolInfo toolInfo = trayOrToolInfoService.selectByTrayNo(handleBindCellDto.getTrayNo());
        if(toolInfo==null)
            throw new BussinessException("当前托盘"+handleBindCellDto.getTrayNo()+"基础数据尚未维护");
        List<String> cells = handleBindCellDto.getCells().stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        if(cells.size()==0)
            throw new BussinessException("托盘"+handleBindCellDto.getTrayNo()+"上传绑定的电芯为空");
        List<CellUploadView> cellUploadViews = cellUploadService.selectByCellList(cells);
        if(cellUploadViews==null)
            throw new BussinessException("托盘"+handleBindCellDto.getTrayNo()+"当前所有电芯都未维护");
        /**
         * 记录变更前的日志
         */
        LogUtils.getInstance(PltInfoServiceImpl.class).info("托盘"+handleBindCellDto.getTrayNo()+"人工组盘【"+JSON.toJSONString(cellUploadViews)+"】");
        List<String> originCells = cellUploadViews.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        cells.removeAll(originCells);
        if(cells.size()>0){
            String cellStr = JSON.toJSONString(cells);
            LogUtils.getInstance(PltInfoServiceImpl.class).error("托盘"+handleBindCellDto.getTrayNo()+"电芯["+cellStr+"]在当前系统不存在记录！请先维护");
            throw new BussinessException("托盘"+handleBindCellDto.getTrayNo()+"电芯["+cellStr+"]在当前系统不存在记录！请先维护");
        }
        //判断是否绑定了其他托盘
        List<Long> trayIds = cellUploadViews.stream().filter(c->StringUtil.isNoneEmpty(c.getTrayId())).map(c->c.getTrayId()).collect(Collectors.toList());
        if(trayIds!=null && trayIds.size()>0)
            throw new BussinessException("托盘"+handleBindCellDto.getTrayNo()+"绑定失败，当前存在已经帮盘的电芯");
        //判断当前需要被绑定的托盘是否已经绑定了其他电芯
        PltInfo pltInfo = pltInfoMapper.selectByTrayNo(handleBindCellDto.getTrayNo());
        if(pltInfo!=null)
            throw new BussinessException("托盘"+handleBindCellDto.getTrayNo()+"绑定失败，当前托盘已经绑定了其他电芯");
        List<String> processCodes = cellUploadViews.stream().filter(c->StringUtil.isNoneEmpty(c.getProcessCode())).map(c->c.getProcessCode()).collect(Collectors.toList());
        if(processCodes==null ||processCodes.size()==0 )
            throw new BussinessException("托盘"+handleBindCellDto.getTrayNo()+"绑定失败，当前电芯不存在工艺");
        if(processCodes.size()!=handleBindCellDto.getCells().size())
            throw new BussinessException("托盘"+handleBindCellDto.getTrayNo()+"绑定失败，当前电芯不存在工艺");
//        List<String> processDistinct = processCodes.stream().distinct().collect(Collectors.toList());
//        if(processDistinct.size()>1)
//            throw new BussinessException("托盘"+handleBindCellDto.getTrayNo()+"绑定失败，当钱绑定的电芯工序不一致");

        //创建组盘记录
        List<BindCellDto> cellList =handleBindCellDto.getCells();
        cellList.forEach(c->{
            c.setTrayId(toolInfo.getId());
            c.setCellState(handleBindCellDto.getCellState());
            c.setProcessId(handleBindCellDto.getProcessId());
        });
        try{
           int i = cellUploadService.updateTrayIdAndCellState(toolInfo,handleBindCellDto.getCells());
        }catch (Exception ex){
           throw new BussinessException("创建组盘信息失败"+ex.getMessage());
        }
        return Result.ok(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int breakUp(Long id) {
        /**获取当前ID托盘的详细信息*/
        PltInfo info = pltInfoMapper.selectByPrimaryKey(id);
        if(info==null){
           throw new BussinessException("组盘信息为空");
        }
        List<CellUploadView> cellUploadViews = cellUploadService.selectByTrayTrayNo(info.getTrayNo());
        if(cellUploadViews==null){
            throw new BussinessException("组盘信息为空");
        }
        /**插入拆盘信息入SplitPltApply中*/
        SplitPltApply splitPltApply = new SplitPltApply();
        splitPltApply.setStatus(0);
        splitPltApply.saveInit();
        splitPltApply.setId(BaseUtil.getLongId());
        splitPltApply.setActId(info.getActId());
        splitPltApply.setTrayId(info.getTrayId());
        splitPltApply.setTrayNo(info.getTrayNo());
        List<CellChannelPo> cellChannelPos = cellUploadViews.stream().map(c->{
            CellChannelPo po = new CellChannelPo();
            po.setCell(c.getCellBarCode());
            po.setCh(c.getChannel());
            po.setPc(c.getProcessCode());
            return po;
        }).collect(Collectors.toList());
        int i = splitPltApplyMapper.insert(splitPltApply);
        if(i<=0)
            throw new BussinessException("创建接盘信息失败");
        /**上传MES部分
         * 特殊处理，若不许上传MES，需要在此删除改代码段
         */
        Fms2MesSplitInfoPo fms2MesSplitInfoPo = new Fms2MesSplitInfoPo();
        List<Fms2MesSplitInfoPo.Cells> cells = new ArrayList<>();
        fms2MesSplitInfoPo.setContainerNameList(cells);
        if(cellUploadViews.size()>0){
            fms2MesSplitInfoPo.setMfgLineName(cellUploadViews.get(0).getLineNo());
            fms2MesSplitInfoPo.setTrayName(info.getTrayNo());
            cellUploadViews.forEach(c->{
                Fms2MesSplitInfoPo.Cells _cells = new Fms2MesSplitInfoPo.Cells();
                _cells.setContainerName(c.getCellBarCode());
                _cells.setContainerLocation(c.getChannel());
                cells.add(_cells);
            });
        }
        String resourceKey =MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.SPLIT_INFO);
        String jsomStr = MyObjectUtils.serialize(fms2MesSplitInfoPo);
        FmsToMesInter fmsToMesInter = new FmsToMesInter();
        fmsToMesInter.setBizCode(MesConstant.FMS2MESKey.SPLIT_INFO.getValue());
        fmsToMesInter.setContent(jsomStr);
        fmsToMesInter.setResourceKey(resourceKey);
        fmsToMesInter.setSendState(MyConstant.FmsToMesStates.OK.getValue());
        fmsToMesInter.setType(MyConstant.FmsToMesTypes.YES_CACHE_TO_MES.getValue());
         i = fmsToMesInterService.save(fmsToMesInter);
         if(i<=0)
             throw new BussinessException("创建接盘信息失败,缓存MES上报解盘信息错误");
        /**修改当前托盘绑定电芯数据*/
        Result result = cellUploadService.unBindTrayByTrayId(info.getTrayId());
        if(!result.isSuccess()){
            throw new BussinessException("创建接盘信息失败");
        }
        /**删除当前托盘信息*/
        int delete = pltInfoMapper.deleteByPrimaryKey(info.getId());
        if(i<=0)
            throw new BussinessException("创建接盘信息失败");
        return delete;
    }

    @Override
    public int insert(PltInfo plt) {
        return pltInfoMapper.insert(plt);
    }

    @Override
    public int updatePltByTrayNo(UpdatePltBindPo updatePltBindPo) {
        return pltInfoMapper.updatePltByTrayNo(updatePltBindPo);
    }

    @Override
    public int updateTrayProcessCode(String processId, Date lastModifyTime, String lastModifyUser, String trayNo, String origin_processId) {
        return 0;
    }

    @Override
    public PltInfoView selectPltViewByTrayNo(String trayNo) {
        return pltInfoViewMapper.selectPltViewByTrayNo(trayNo);
    }

}
