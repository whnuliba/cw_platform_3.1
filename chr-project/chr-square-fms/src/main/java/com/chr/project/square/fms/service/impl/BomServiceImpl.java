package com.chr.project.square.fms.service.impl;


import com.chr.base.BaseServiceImpl;
import com.chr.base.BaseUtil;
import com.chr.common.ErrorCode;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.project.square.fms.entity.BomInfo;
import com.chr.project.square.fms.entity.BomItem;
import com.chr.project.square.fms.entity.BomSubItem;
import com.chr.project.square.fms.mapper.BomInfoMapper;
import com.chr.project.square.fms.mapper.BomItemMapper;
import com.chr.project.square.fms.mapper.BomSubItemMapper;
import com.chr.project.square.fms.service.BomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/8/15 9:36
 * VERSION 1.0
 */
@Service
public class BomServiceImpl extends BaseServiceImpl<BomInfoMapper, BomInfo> implements BomService {
    @Autowired
    private BomInfoMapper bomInfoMapper;
    @Autowired
    private BomItemMapper bomItemMapper;
    @Autowired
    private BomSubItemMapper bomSubItemMapper;
    @Override
    protected BomInfoMapper mapper() {
        return bomInfoMapper;
    }

    @Override
    protected BomInfo defaultModel() {
        return new BomInfo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED,isolation = Isolation.READ_UNCOMMITTED)
    public synchronized Result saveBom(BomInfo bomInfo) {
        //对于bom表，新增和变更、删除必须严格分开
        BomInfo bom = bomInfoMapper.selectByBomName(bomInfo.getBomName(),bomInfo.getBomRevision());
        if(null!=bom)
            return Result.ok(false, MessageFormat.format("当前已经存在相同的bom名称{0}和版本号{1}",bomInfo.getBomName(),bomInfo.getBomRevision()));
        bomInfo.saveInit();
        bomInfo.setId(BaseUtil.getUUID());
        List<BomSubItem> subItems = new ArrayList<>();
        List<BomItem> bomItems = new ArrayList<>();
        if(bomInfo.getItemList()!=null && bomInfo.getItemList().size()>0)
          bomItems = bomInfo.getItemList().stream().map(c-> {
            c.saveInit();
            c.setId(BaseUtil.getUUID());
            c.setBomId(bomInfo.getId());
            if(c.getSubItemList() !=null && c.getSubItemList().size()>0)
               subItems.addAll(c.getSubItemList().stream().map(d->{
                   d.saveInit();
                   d.setId(BaseUtil.getUUID());
                   d.setItemId(c.getId());
                   return d;}).collect(Collectors.toList()));
            return c;
          }).collect(Collectors.toList());
         else return Result.ok(false);
        int i =bomInfoMapper.insert(bomInfo);
        if(i<=0) return Result.ok(false,ErrorCode.UPDATE_FAIL.message());
         i =bomItemMapper.insertBatch(bomItems);
         if(i<=0) throw new BussinessException(ErrorCode.UPDATE_FAIL);
         if(bomItems!=null && bomItems.size()>0){
             i =bomSubItemMapper.insertBatch(subItems);
             if(i<=0) throw new BussinessException(ErrorCode.UPDATE_FAIL);
         }
        return Result.ok(true);
    }

    @Override
    public Page<BomInfo> getPages(Page<BomInfo> page) {
        Page<BomInfo> pages = super.getPages(page);
        pages.getData().stream().forEach(item -> {
            List<BomItem> byBomId = bomItemMapper.getDataByBomId(item.getId());
            byBomId.stream().forEach(bomItem -> {
                List<BomSubItem> bomItemId = bomSubItemMapper.getDataByBomItemId(bomItem.getId());
                bomItem.setSubItemList(bomItemId);
            });
            item.setItemList(byBomId);
        });
        return pages;
    }
}
