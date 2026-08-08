package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.CellProductProcessViewHis;
import com.chr.project.square.fms.his.entity.CellUploadView;
import com.chr.project.square.fms.his.entity.ProcessInfoHis;
import com.chr.project.square.fms.his.mapper.CellProductProcessViewHisMapper;
import com.chr.project.square.fms.his.mapper.CellUploadViewHisMapper;
import com.chr.project.square.fms.his.service.CellUploadViewHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CellUploadViewHisServiceImpl extends BaseServiceImpl<CellUploadViewHisMapper, CellUploadView> implements CellUploadViewHisService {

    @Autowired
    private CellUploadViewHisMapper celluploadviewMapper;
    @Autowired
    private CellProductProcessViewHisMapper cellProductProcessViewHisMapper;

    @Override
    protected CellUploadViewHisMapper mapper() {
        return celluploadviewMapper;
    }

    @Override
    protected CellUploadView defaultModel() {
        return new CellUploadView();
    }

    @Override
    public Page<CellUploadView> getPages(Page<CellUploadView> page) {
        CellUploadView cellUploadView = page.getRequestData();
        boolean isCellBarCode = !StringUtil.isNoneEmpty(cellUploadView.getCellBarCode());
        boolean isTrayNo = !StringUtil.isNoneEmpty(cellUploadView.getTrayNo());
        boolean isOrderNo = !StringUtil.isNoneEmpty(cellUploadView.getOrderNo());
        boolean isLotNo = !StringUtil.isNoneEmpty(cellUploadView.getLotNo());
        boolean isLineNo = !StringUtil.isNoneEmpty(cellUploadView.getLineNo());
        boolean isCellType = !StringUtil.isNoneEmpty(cellUploadView.getCellType());
        boolean isProcessId = !StringUtil.isNoneEmpty(cellUploadView.getProcessId());
        boolean isBTime = cellUploadView.getBTime() == null;
        boolean isETime = cellUploadView.getETime() == null;
        boolean isCellState = cellUploadView.getCellState() == null;
        Date curr = cellUploadView.getETime();
        if(curr==null)
            curr = new Date();
        if(isCellBarCode && isTrayNo && isOrderNo && isLotNo && isLineNo && isCellType && isProcessId
            && isBTime && isCellState  )
            throw new BussinessException("查询条件不能都为空");
        if(!isCellState && isBTime )
            throw new BussinessException("电芯状态需要和开始时间一起查询");
        if(!isProcessId && isBTime )
            throw new BussinessException("工序需要和开始时间一起查询");
        if(!isOrderNo && isBTime )
            throw new BussinessException("工单需要和开始时间一起查询");
        if(!isLotNo && isBTime )
            throw new BussinessException("批次需要和开始时间一起查询");
        if(!isLineNo && isBTime )
            throw new BussinessException("线体需要和开始时间一起查询");
        if(!isCellType && isBTime )
            throw new BussinessException("电芯类型需要和开始时间一起查询");
        if(!isBTime){
            Long b = cellUploadView.getBTime().getTime();
            Long e = curr.getTime();
            if(e-b<0)
                throw new BussinessException("开始时间不能大于结束时间");
            //只能查询时间长度是6天的电芯
            long timeLen = 6*24*60*60*1000;
            long qlen = e-b;
            if(qlen>=timeLen)
                throw new BussinessException("开始时间和结束时间之间的间隔不能超过6天");
        }
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<CellUploadView> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }

    @Override
    public List<CellProductProcessViewHis> selectCellProcessByCode(String cellBarCode) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        List<CellProductProcessViewHis> productProcessViews = cellProductProcessViewHisMapper.selectCellProcessByCode(cellBarCode);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        if (productProcessViews == null)
            return new ArrayList<CellProductProcessViewHis>();
        List<String> processCodes = productProcessViews.stream().map(c -> c.getProcessCode()).collect(Collectors.toList());//collect(Collectors.toMap(CellProductProcessView::getProcessCode,CellProductProcessView::));
        List<ProcessInfoHis> processInfos = cellProductProcessViewHisMapper.selectByProcessCodes(processCodes);
        if (processInfos == null) return new ArrayList<CellProductProcessViewHis>();
        Map<String, String> processMap = processInfos.stream().collect(Collectors.toMap(ProcessInfoHis::getProcessCode, ProcessInfoHis::getProcessName, (k1, k2) -> k2));
        productProcessViews.forEach(c -> {
            if (processMap.containsKey(c.getProcessCode()))
                c.setProcessNameType(processMap.get(c.getProcessCode()));
        });
        return productProcessViews;
    }
}
