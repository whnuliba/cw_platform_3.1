package com.chr.project.square.fms.service.cyc;

import com.chr.common.result.Result;
import com.chr.project.square.fms.pojo.TrayCellPo;
import com.chr.project.square.fms.pojo.wms.TrayBindPo;

/**
 * @Class TrayOnLineService
 * @author: wanghao
 * @Date:2022/3/14 12:45
 * @Version 1.0
 */
public interface TrayOnLineService {
   Result<Object> cellOnLine(TrayCellPo cells);
   Result<Object> trayBind(TrayBindPo trayBindPo);
}
