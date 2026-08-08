package com.chr.project.square.fms.service.impl.report;

import com.chr.project.square.fms.common.CellStateUtils;
import com.chr.project.square.fms.dto.CellStateDto;
import com.chr.project.square.fms.dto.CellStateParamsDto;
import com.chr.project.square.fms.dto.CellStateResultDto;
import com.chr.project.square.fms.entity.LineInfo;
import com.chr.project.square.fms.entity.ProcessInfo;
import com.chr.project.square.fms.mapper.CellProductProcessViewMapper;
import com.chr.project.square.fms.mapper.LineInfoMapper;
import com.chr.project.square.fms.service.LineInfoService;
import com.chr.project.square.fms.service.ProcessInfoService;
import com.chr.project.square.fms.service.report.CellReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/10/18 16:19
 * VERSION 1.0
 */
@Service
public class CellReportServiceImpl implements CellReportService {
    @Autowired
    private CellProductProcessViewMapper cellProductProcessViewMapper;
    @Autowired
    private ProcessInfoService processInfoService;
    @Autowired
    private LineInfoMapper lineInfoMapper;
    @Override
    public List<CellStateDto.CellStateRowResult> queryCellStateCountByProcess(CellStateParamsDto params) {
        List<CellStateResultDto> lst =cellProductProcessViewMapper.queryCellStateCountByProcess(params);
        LineInfo lineInfo = lineInfoMapper.selectByPrimaryKey(params.getLineId());
        List<CellStateDto.CellStateRowResult> cellStateRowResults = new ArrayList<>();
        //获取全部工序
        List<ProcessInfo> processInfos = processInfoService.queryAllProcess();

        Map<String,String> processMap= processInfos.stream().collect(Collectors.toMap(ProcessInfo::getProcessCode,ProcessInfo::getProcessName,(key1,key2)->key2));
        if(lst!=null && lst.size()>0)
        {
           //转MAP
            Map<String,List<CellStateResultDto>> maps = new HashMap<>();
            lst.forEach(c->{
                if(maps.containsKey(c.getProcessName())){
                     maps.get(c.getProcessName()).add(c);
                }else{
                    List<CellStateResultDto> plst =  new ArrayList<>();//CellStateDto.CellStateResult();
                    plst.add(c);
                    maps.put(c.getProcessName(),plst);
                }
            });
           Iterator<Map.Entry<String,List<CellStateResultDto>>> iterable =  maps.entrySet().iterator();
           while (iterable.hasNext()){
               Map.Entry<String,List<CellStateResultDto>> entry = iterable.next();
               List<CellStateResultDto> states =  entry.getValue();
               CellStateDto.CellStateRowResult ccs  = new CellStateDto.CellStateRowResult();
               for(CellStateResultDto cc :states){
                   int state = cc.getCellState();
                   String first =CellStateUtils.getCellStateFirst(state);
                   ccs.setProcessName(processMap.get(cc.getProcessName()));
                   ccs.setProcessCode(cc.getProcessName());
                   ccs.setLineId(params.getLineId());
                   ccs.setLineNo(lineInfo.getLineNo());
                   switch (first){
                       case CellStateUtils.OK:
                           ccs.setOk(CellStateUtils.getCellStateType(first));
                           ccs.setOkCount(cc.getTotal());
                           break;
                       case CellStateUtils.NG:
                           ccs.setNg(CellStateUtils.getCellStateType(first));
                           ccs.setNgCount(cc.getTotal());
                           break;
                       case CellStateUtils.RT :
                           ccs.setRt(CellStateUtils.getCellStateType(first));
                           ccs.setRtCount(cc.getTotal());
                           break;
                   }
               }
               cellStateRowResults.add(ccs);
           }
        }
        return cellStateRowResults;
    }
}
