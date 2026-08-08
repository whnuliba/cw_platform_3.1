package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.project.square.fms.dto.BindCellDto;
import com.chr.project.square.fms.dto.CellResultUpdateDto;
import com.chr.project.square.fms.dto.upload.UpdateFirstLiquidWeightDto;
import com.chr.project.square.fms.entity.CellUpload;
import com.chr.project.square.fms.pojo.UploadCellPo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CellUploadMapper  extends BaseLongMapper<CellUpload> {
    CellUpload selectByCellBarCode(String cellBarCode);
    int updateBatchTrayIdAndCellState(List<BindCellDto> cells);
    int updateTrayIdAndCellState(BindCellDto cellDto);
    List<CellUpload> selectByTrayId(Long trayId);
    int updateProcessIdByBarCode(@Param("processId") String processId, @Param("cellBarCode") String cellBarCode);
    int updateProcStateByBarCode(@Param("processId") String processId, @Param("cellBarCode") String cellBarCode,@Param("cellState") Integer cellState,@Param("processId1") String processId1,@Param("errorCode") String errorCode,@Param("remark") String remark);
    int unBindTrayByCellBarCode(List<String> list);
    int unBindTrayByTrayId(Long trayId);
    int updateProcStateAndK1ByBarCode(@Param("k1") BigDecimal k1, @Param("processId") String processId, @Param("cellBarCode") String cellBarCode, @Param("cellState") Integer cellState, @Param("processId1") String processId1, @Param("errorCode") String errorCode, @Param("remark") String remark);
    int updateSplitCell(@Param("trayId") Long trayId,@Param("cellBarCode") String cellBarCode,@Param("channel") Integer channel);
    int updateBindCell(@Param("trayId") Long trayId,@Param("cellBarCode") String cellBarCode,@Param("channel") Integer channel);
    int insertList(List<CellUpload> list);
    int batchSubLineStateByCellBarCode(@Param("list") List<String> list,@Param("lineState")Integer lineState,@Param("lineState1")Integer lineState1);
    int updateSubLineStateByCellBarCode(@Param("cellBarCode") String cellBarCode,@Param("lineState")Integer lineState,@Param("lineState1")Integer lineState1);
    int updateProcessIdByTrayId(String processId,Long trayId,String processId1);
    int updateProcessIdByCellBarCode(String processId,String cellBarCode,String processId1);

    /**
     * 修改电芯属性
     * @param cellResultUpdateDto
     * @return
     */
    int updateNormalByCellBarCode(CellResultUpdateDto cellResultUpdateDto);

    /**
     * 变更典型状态
     * @param cellState
     * @param list
     * @return
     */
    int updateCellStateByNotTray(@Param("modifyUser") String modifyUser,@Param("cellState") Integer cellState,@Param("oldCellState") Integer oldCellState,@Param("list") List<String> list,@Param("lineState") Integer lineState);

    int updateCellState(@Param("modifyUser") String modifyUser,@Param("oldCellState") Integer oldCellState,@Param("cellState") Integer cellState,@Param("list") List<String> list);

    int updateFirstInjectWeightByCellCode(UpdateFirstLiquidWeightDto updateFirstLiquidWeightDto);

    /**
     * 归档之后删除历史电芯
     * @param list
     * @return
     */
    int deleteArchiveByCellBarCodes(List<String> list);
    /**
     * 工序拦截
     */
    int updateStopProcessCodeByCellBarCodes(@Param("stopProcessId") String stopProcessId,@Param("reason") String reason,@Param("list") List<String> list);

    int updateLineOrderTypeByCellBarCodes(@Param("lineId") Long lineId,@Param("cellTypeId") Long cellTypeId,@Param("orderId") Long orderId,@Param("list") List<String> list);

    /**
     * 批量插入
     * @return
     */
    int batchInsert(List<UploadCellPo> list);

    int batchUpdateProcess(String processId ,List<String> list,String origin_processId);
}
