package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.*;
import com.chr.project.square.fms.dto.upload.UpdateFirstLiquidWeightDto;
import com.chr.project.square.fms.entity.*;
import com.chr.project.square.fms.pojo.BindCellPo;
import com.chr.project.square.fms.pojo.CellUploadPo;
import com.chr.project.square.fms.vo.CellProductProcessViewVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/29 9:25
 * VERSION 1.0
 */
public interface CellUploadService  extends BaseLongService<CellUpload> {
    public Result uploadCell(List<FirstCellUploadDto> firstCellUploadDtos);
    public Page<CellUploadView> getCells(Page<CellUploadViewDto> page);
    int updateBatchTrayIdAndCellState(List<BindCellDto> cells);
    int updateTrayIdAndCellState(TrayOrToolInfo toolInfo, List<BindCellDto> cells);
    List<CellUpload> selectByTrayId(Long trayId);
    List<CellUploadView> selectByTrayTrayNo(String trayNo);
    CellUploadView selectByCellBarCode(String cellBarCode);
    List<CellUploadView> selectByCellList(List<String> list);
    int updateProcessIdByBarCode(String processId, String cellBarCode);
    int updateProcStateByBarCode(String processId,String cellBarCode,Integer cellState,String processId1,String errorCode,String remark);
    int updateProcStateAndK1ByBarCode(BigDecimal k1, String processId, String cellBarCode, Integer cellState, String processId1, String errorCode, String remark);

    //查询电芯信息
    Result<CellDtsDto.CellDtsSubDto> getCellValues(CellDtsDto cellDtsDto);
    //通过托盘回去电芯明细
    Result<List<CellProductProcessViewVo>> cellValueByProcess(CellDtsDto cellDtsDto);

    List<TrayCellDto> selectTrayCellByTrayNo(String trayNo);
    List<CellProductProcessView>  selectCellProductProcess(String cellBarCode);

    List<CellProductProcessView> selectCellProcessByCode(String cellBarCode);

    //拆盘前获取电芯数据
    Result<List<CellUploadView>> wcsRequestSplit(String trayNo);

    Result unBindTrayByCellBarCode(List<String> list);
    Result unBindTrayByTrayId(Long trayId);

    int manualSave(CellUpload record);

    /**
     * 单电芯拆盘
     * @param bindCellPos
     * @return
     */
    int updateSplitCell(BindCellPo bindCellPos);
    /**
     * 单电芯组盘
     * @param bindCellPos
     * @return
     */
    int updateBindCell(BindCellPo bindCellPos);

    /**
     *
     * @param list 条码列表
     * @param lineState 上线状态
     * @param lineState1 上线状态
     * @return
     */
    int batchSubLineStateByCellBarCode(List<String> list,Integer lineState,Integer lineState1);

    int updateSubLineStateByCellBarCode(String cellBarCode,Integer lineState,Integer lineState1);
    /**
     * 通过托盘变更电池工艺
     * @param trayNo
     * @param process
     * @return
     */
    Result changeProcessByTrayCode(String trayNo,String process);
    /**
     * 通过电芯变更电池工艺
     * @param cellBarCode
     * @param process
     * @return
     */
    Result changeProcessByCellBarCode(String cellBarCode,String process);

    /**
     * 通过托盘变更电池工艺
     * @param trayId
     * @param processId1
     * @return
     */
    Result updateProcessIdByTrayId(String processId,Long trayId,String processId1) throws Exception;

    /**
     * 修改电芯属性
     * @param cellResultUpdateDto
     * @return
     */
    int updateNormalByCellBarCode(CellResultUpdateDto cellResultUpdateDto);
    /**
     * 变更电芯状态为作废
     */
    int updateCellState(int cellState,List<String> list);

    int updateCellStateByNotTray(Integer cellState,List<String> list, Integer lineState);

    int updateFirstInjectWeightByCellCode(UpdateFirstLiquidWeightDto updateFirstLiquidWeightDto);

    /**
     * 归档之后删除历史电芯
     * @param list
     * @return
     */
    Result deleteArchiveByCellBarCodes(List<String> list);

    Result singleCellSplit(String ... cellBarCode);
    Result updateStopProcessCodeByCellBarCodes(StopProcessDto dto);
    /**
     * 取消电芯拦截
     */
    Result cancelStopProcessCodeByCellBarCodes(String str);


    /**
     * 取消电芯拦截
     */
    Result updateLineOrderTypeByCellBarCodes(UpdateCellLineOrderType dto);

    /**
     * 扫码获取电芯信息
     */
    List<ScanCellBarCodeInfo> selectScanCellBarCode(String cellBarCode);

    int batchUpdateProcess(String processId ,List<String> list,String origin_processId);

    List<CellUploadPo> selectCellStateByTrayId(Long trayId);

    List<CellUploadPo> selectCellStateByCells(List<String> list);

}
