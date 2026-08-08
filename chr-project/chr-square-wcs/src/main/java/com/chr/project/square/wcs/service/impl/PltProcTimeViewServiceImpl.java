package com.chr.project.square.wcs.service.impl;

import com.chr.common.result.Page;
import com.chr.project.square.wcs.mapper.InvPltProcTimeViewMapper;
import com.chr.project.square.wcs.entity.InvPltProcTimeView;
import com.chr.project.square.wcs.mapper.PltProcTimeViewMapper;
import com.chr.project.square.wcs.service.PltProcTimeViewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PltProcTimeViewServiceImpl  implements PltProcTimeViewService {

    @Autowired
    private PltProcTimeViewMapper pltproctimeviewMapper;
    @Autowired
    private InvPltProcTimeViewMapper invPltProcTimeViewMapper;

    @Override
    public Page<InvPltProcTimeView> getPages(Page<InvPltProcTimeView> page) {
        List mapperPage = invPltProcTimeViewMapper.getPage(page);
        int mapperTotal = invPltProcTimeViewMapper.getTotal(page);
        page.setData(mapperPage);
        page.setTotal(mapperTotal);
        page.getData().stream().forEach(item -> {
            if(item.getTimeOut() != null){
                long time = (System.currentTimeMillis() - item.getFinishTime().getTime()) / 1000;
                long D = time / 86400;
                long H = (time % 86400) / 3600;
                long M = ((time % 86400) % 3600) / 60;
                long S = ((time % 86400) % 3600) % 60;
                String HString = (H < 10)? String.format("%02d",Math.abs(H)) : String.valueOf(Math.abs(H));
                String MString = (M < 10)? String.format("%02d",Math.abs(M)) : String.valueOf(Math.abs(M));
                String SString = (S < 10)? String.format("%02d",Math.abs(S)) : String.valueOf(Math.abs(S));
                if(time > 0){
                    item.setDifferenceTime("超出：" + Math.abs(D) + "天"
                            + HString + "小时" + MString + "分钟" + SString + "秒");
                }else {
                    item.setDifferenceTime("剩余：" + Math.abs(D) + "天"
                            + HString + "小时" + MString + "分钟" + SString + "秒");
                }
            }
        });
        return page;
    }

    public static void main(String[] args) {
        System.out.println();
    }
}
