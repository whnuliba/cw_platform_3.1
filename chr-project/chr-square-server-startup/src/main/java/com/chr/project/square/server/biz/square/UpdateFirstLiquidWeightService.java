package com.chr.project.square.server.biz.square;

import com.chr.cache.LockKeys;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.upload.UpdateFirstLiquidWeightDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.ProcessFlowView;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class UpdateFirstLiquidWeightService extends AbstractDeviceParse<List<UpdateFirstLiquidWeightDto>> {
    private final static String PROCESS_CODE ="G7006";
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private ProcessFlowService processFlowService;
    @Autowired
    private CellUploadService cellUploadService;
    @Override
    protected ResponseEntity<Object> execute(List<UpdateFirstLiquidWeightDto> device) {
        if(device==null || device.size()==0){
            return ResponseEntity.error("上传数据为空");
        }
        for(UpdateFirstLiquidWeightDto li :device){
            if(li.getWeight()<=0)
                return ResponseEntity.error("上传的电芯【"+li.getCellBarCode()+"】数据注液数据不正常");
            if(!StringUtil.isNoneEmpty(li.getCellBarCode()))
                return ResponseEntity.error("上传的电芯条码为空!");
        }
        if(device.size()>200){
            return ResponseEntity.error("每一只能批量更新100条!");
        }
        //工序判断，若电芯在二注以及二注之前，可以上传
        List<String> barCodes = device.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
        List<CellUploadView> list = cellUploadService.selectByCellList(barCodes);
        if(list==null || list.size()==0){
            return ResponseEntity.error("系统不存在当前电芯!");
        }
        List<Long> celltypes = list.stream().map(c->c.getCellTypeId()).distinct().collect(Collectors.toList());
        if(celltypes==null || celltypes.size()==0)
            return ResponseEntity.error("没有找到对应的电芯型号!");
        if(celltypes.size()!=1){
            return ResponseEntity.error("这批电芯存在多个型号!");
        }
        Map<String,String> cellProcess  = list.stream().collect(Collectors.toMap(CellUploadView::getCellBarCode,CellUploadView::getProcessCode,(k1, k2)->k2));
        Result<List<ProcessFlowView>> resultList = processFlowService.getProcessFlows(celltypes.get(0));
        if(!resultList.isSuccess())
            return ResponseEntity.error("当前电芯不存在工艺流程");
        List<ProcessFlowView> processFlowViews = resultList.getData();
        RLock lock =redissonClient.getLock(LockKeys.LOCK_UPDATE_FIRST_WEIGHT);
        try {
            if(lock.tryLock(20,60, TimeUnit.SECONDS)) {
                List<String> failList = new ArrayList<>();
                try{
                    Optional<ProcessFlowView> optional  =processFlowViews.stream().filter(c->PROCESS_CODE.equals(c.getProcessCode())).findFirst();
                    Map<String,Integer> integerMap = processFlowViews.stream().collect(Collectors.toMap(ProcessFlowView::getProcessCode,ProcessFlowView::getFlowSort));
                    if(!optional.isPresent())
                      return ResponseEntity.error("当前电芯不存在工艺流程");
                    int firstSort = optional.get().getFlowSort();
                    device.forEach(c->{
                        if(!cellProcess.containsKey(c.getCellBarCode()))
                            return;
                        String pc = cellProcess.get(c.getCellBarCode());
                        if(!integerMap.containsKey(pc))
                            return;
                        if(integerMap.get(pc)>firstSort)
                            return;
                        int i = cellUploadService.updateFirstInjectWeightByCellCode(c);
                        if(i<=0) failList.add(c.getCellBarCode());
                    });
                    if(failList.size()==0){
                        return ResponseEntity.success("ok");
                    }else{
                        return ResponseEntity.error(failList);
                    }
                }catch (Exception ex){
                    return ResponseEntity.error(ex.getMessage());
                }finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            return ResponseEntity.error(e.getMessage());
        }
        return ResponseEntity.error("");
    }
}
