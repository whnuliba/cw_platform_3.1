package com.chr.project.square.server.biz.cyc;

import com.alibaba.fastjson.JSON;
import com.chr.common.Constant;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.dto.ChargeInStationReturnDto;
import com.chr.project.square.fms.entity.PltInfoView;
import com.chr.project.square.fms.pojo.CellUploadPo;
import com.chr.project.square.fms.pojo.TrayInStationPo;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import com.chr.project.square.server.MyConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * @Class TrayInStationCheckService
 * @author: wanghao
 * @Date:2022/3/15 12:34
 * @Version 1.0
 * @Dsc 托盘入栈,主要用于充放电、OCV、dcr
 */
@Service(MyConstant.BEAN_TRAY_IN_STATION_CHECK)
public class TrayInStationCheckByCdService extends AbstractDeviceParse<TrayInStationPo> {
    @Autowired
    private PltInfoService pltInfoService;
    @Autowired
    private CellUploadService cellUploadService;
    @Override
    protected ResponseEntity<Object> execute(TrayInStationPo device) {
        if(!StringUtil.isNoneEmpty(device.getTrayNo())
                ||!StringUtil.isNoneEmpty(device.getProcessCode()))
        {
            return ResponseEntity.error("传入的数据存在空参数，托盘和工艺必须不能为空"+ JSON.toJSONString(device));
        }
        //检查当前托盘工艺是否正确,若托盘工艺正确，电芯工艺全部正确，说明该盘电芯存在问题
        PltInfoView pltInfo =  pltInfoService.selectPltViewByTrayNo(device.getTrayNo());
        if(pltInfo==null)
            return ResponseEntity.error("当前托盘已经注销或者未上线，请进FMS检查数据一致性"+ JSON.toJSONString(device));
        String pltCurrProcess =pltInfo.getProcessCode();
        if(!StringUtil.isNoneEmpty(pltCurrProcess))
        {
            return ResponseEntity.error("当前托盘工序为空，没有指定工序，数据存在问题，请联系系统管理员"+ JSON.toJSONString(device));
        }
        if(!pltCurrProcess.equals(device.getProcessCode()))
        {
            return ResponseEntity.error(MessageFormat.format("当前托盘工序不正确，实际系统工艺[{0}],请求的工艺[{1}]",pltCurrProcess,device.getDeviceNo()));
        }
        List<CellUploadPo> cells= cellUploadService.selectCellStateByTrayId(pltInfo.getTrayId());
        if(cells.size()==0)
        {
            return ResponseEntity.error(MessageFormat.format("当前托盘[{0}]工不存在电芯信息!",device.getTrayNo()));
        }
        List<String> processlst = new ArrayList<>();
        List<Integer> cellStates = new ArrayList<>();
        List<BindCellDto> myCells = new ArrayList<>();
        cells.forEach(c->{
            BindCellDto bindCellDto = new BindCellDto();
            bindCellDto.setCellBarCode(c.getCellBarCode());
            bindCellDto.setCellState(c.getCellState());
            processlst.add(c.getProcessCode());
            cellStates.add(c.getCellState());
            myCells.add(bindCellDto);
        });
        if(!processlst.contains(device.getProcessCode())){
            return ResponseEntity.error(MessageFormat.format("当前托盘[{0}]在系统记录全盘工序NG",device.getTrayNo()));
        }
        if(!cellStates.contains(Constant.CellStates.OK.getValue())){
            return ResponseEntity.error(MessageFormat.format("当前托盘[{0}]在系统记录全盘电芯NG",device.getTrayNo()));
        }
        ChargeInStationReturnDto chargeInStationReturnDto = new ChargeInStationReturnDto();
        chargeInStationReturnDto.setTrayNo(device.getTrayNo());
        chargeInStationReturnDto.setCells(myCells);
        return ResponseEntity.success(chargeInStationReturnDto);
    }
}
