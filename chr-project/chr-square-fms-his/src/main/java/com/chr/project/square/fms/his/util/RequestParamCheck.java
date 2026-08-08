package com.chr.project.square.fms.his.util;

import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.project.square.fms.his.entity.ChargeResultFmsHis;

import java.util.Date;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.fms.his.util
 * @ClassName: RequestParamCheck
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/12/09 09:51
 * @Version: 1.0
 */
public class RequestParamCheck {
    public static void checkParam(String CellBarCode, String PltCode, String LotNo
            , String LineId, String CellType, Date BDate
            , Date EDate, Integer CellState) {
        boolean isCellBarCode = !StringUtil.isNoneEmpty(CellBarCode);
        boolean isPltCode = !StringUtil.isNoneEmpty(PltCode);
        boolean isLotNo = !StringUtil.isNoneEmpty(LotNo);
        boolean isLineNo = !StringUtil.isNoneEmpty(LineId);
        boolean isCellType = !StringUtil.isNoneEmpty(CellType);
        boolean isBTime = BDate == null;
        boolean isETime = EDate == null;
        boolean isCellState = CellState == null;
        Date curr = EDate;
        if(curr==null)
            curr = new Date();
        if(isCellBarCode && isLotNo && isLineNo && isCellType  && isPltCode
                && isBTime && isCellState  )
            throw new BussinessException("查询条件不能都为空");
        if(!isCellState && isBTime )
            throw new BussinessException("电芯状态需要和开始时间一起查询");
        if(!isLotNo && isBTime )
            throw new BussinessException("批次需要和开始时间一起查询");
        if(!isLineNo && isBTime )
            throw new BussinessException("线体需要和开始时间一起查询");
        if(!isCellType && isBTime )
            throw new BussinessException("电芯类型需要和开始时间一起查询");
        if(!isBTime){
            Long b = BDate.getTime();
            Long e = curr.getTime();
            if(e-b<0)
                throw new BussinessException("开始时间不能大于结束时间");
            //只能查询时间长度是6天的电芯
            long timeLen = 6*24*60*60*1000;
            long qlen = e-b;
            if(qlen>=timeLen)
                throw new BussinessException("开始时间和结束时间之间的间隔不能超过6天");
        }
    }
}
