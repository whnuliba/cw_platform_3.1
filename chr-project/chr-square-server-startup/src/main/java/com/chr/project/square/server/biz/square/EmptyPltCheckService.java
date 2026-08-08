package com.chr.project.square.server.biz.square;

import com.chr.common.ErrorCode;
import com.chr.common.StringUtil;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.dto.SplitPltApplyDto;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.entity.TrayOrToolInfo;
import com.chr.project.square.fms.service.PltInfoService;
import com.chr.project.square.fms.service.TrayOrToolInfoService;
import com.chr.project.square.server.AbstractDeviceParse;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.MessageFormat;

/**
 * ClassName EmptyPltCheckService
 * Description 空托盘校验
 * Create by 王浩
 * Date 2021/9/9 9:42
 * 1.根据托盘号查询工装信息（需要存在）
 * 2.根据托盘号查询组盘信息（不能存在组盘信息）
 */
public class EmptyPltCheckService extends AbstractDeviceParse<SplitPltApplyDto> {
    @Autowired
    private TrayOrToolInfoService trayOrToolInfoService;
    @Autowired
    private PltInfoService pltInfoService;
    @Override
    protected ResponseEntity<Object> execute(SplitPltApplyDto device) {
        String trayNo = device.getTrayNo();
        if(!StringUtil.isNoneEmpty(trayNo))
            return ResponseEntity.error("托盘信息不能为空");
        TrayOrToolInfo toolInfo = trayOrToolInfoService.selectByTrayNo(trayNo);
        if(toolInfo==null)
            return ResponseEntity.error(MessageFormat.format("当前托盘{0}不存在基础数据，请先维护",device));
         PltInfo pltInfo = pltInfoService.selectByTrayNo(trayNo);
         if(pltInfo!=null)
             return ResponseEntity.error(ErrorCode.PLT_IS_NOT_NULL.code(),MessageFormat.format("当前托盘{0}已经产生组盘信息",device));
        return ResponseEntity.success("ok");
    }
}
