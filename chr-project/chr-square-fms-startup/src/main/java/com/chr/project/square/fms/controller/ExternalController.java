package com.chr.project.square.fms.controller;

import com.chr.common.*;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.CellUploadViewDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.service.CellUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping(FmsUrlConstant.FMS_EXTERNAL)
public class ExternalController {
    @Autowired
    private CellUploadService cellUploadService;
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_EXTERNAL_INVOKE_CELL)
    public ResponseEntity invokeCell(@RequestBody Page<CellUploadViewDto> data){
        LogUtils.getInstance(this.getClass()).error("MES发起查询请求-查询电芯数据");
        if(data==null || data.getRequestData()==null)
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if(data.getPageSize()>100){
            return ResponseEntity.error("访问尺寸不能超错100");
        }
        CellUploadViewDto cellUploadViewDto = data.getRequestData();
        boolean isProcessCode = !StringUtil.isNoneEmpty(cellUploadViewDto.getProcessCode());
        boolean isTrayNo = !StringUtil.isNoneEmpty(cellUploadViewDto.getTrayNo());
        boolean isCellBarCode = !StringUtil.isNoneEmpty(cellUploadViewDto.getCellBarCode());
        boolean isBTime = cellUploadViewDto.getBTime()==null;
        boolean isCellState =cellUploadViewDto.getCellState()==null;
        Date curr = cellUploadViewDto.getETime();
        if(curr==null)
            curr = new Date();
        if(isProcessCode&& isTrayNo&& isCellBarCode&&isBTime && isCellState)
            return ResponseEntity.error("查询条件不能都为空");
        if(isCellState && isBTime )
            return ResponseEntity.error("状态需要和开始时间一起查询");
        if(isProcessCode && isBTime )
            return ResponseEntity.error("工序需要和开始时间一起查询");

        if(!isBTime){
            Long b = cellUploadViewDto.getBTime().getTime();
            Long e = curr.getTime();
            if(e-b<0)
                return ResponseEntity.error("开始时间不能大于结束时间");
            //只能查询时间长度是6天的电芯
            long timeLen = 6*24*60*60*1000;
            long qlen = e-b;
            if(qlen>=timeLen)
                return ResponseEntity.error("开始时间和结束时间之间的间隔不能超过6天");
        }
        Page<CellUploadView> _page =  cellUploadService.getCells(data);
        List<CellUploadView> list = _page.getData();
        List<ValueObject> objectList = MyObjectUtils.getEnumList(Constant.CellStates.values());
         Map<Object,Object> map = objectList.stream().collect(Collectors.toMap(ValueObject::getValue,ValueObject::getName));
        list.forEach(c->{
            if(map.containsKey(c.getCellState()))
              c.setUdf4(map.get(c.getCellState()).toString());
        });
        return ResponseEntity.success(_page);
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_EXTERNAL_INVOKE_CELL_STATE)
    public ResponseEntity<List<ValueObject>> getCellState() {
        LogUtils.getInstance(this.getClass()).error("MES发起查询请求-查询电芯状态");
        List<ValueObject> objectList = MyObjectUtils.getEnumList(Constant.CellStates.values());
        return ResponseEntity.success(objectList);
    }
}
