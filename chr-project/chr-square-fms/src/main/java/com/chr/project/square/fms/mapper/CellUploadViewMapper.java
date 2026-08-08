package com.chr.project.square.fms.mapper;

import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.CellUploadViewDto;
import com.chr.project.square.fms.dto.TrayCellDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.pojo.CellUploadPo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CellUploadViewMapper {
    CellUploadView selectByPrimaryKey(String id);
    List<CellUploadView> getCells(Page<CellUploadViewDto> data);
    int getCellsTotal(Page<CellUploadViewDto> data);
    List<CellUploadView> selectByTrayTrayNo(String trayNo);
    CellUploadView selectByCellBarCode(String cellBarCode);
    List<CellUploadView> selectByCellList(List<String> list);
    List<TrayCellDto>  selectTrayCellByTrayNo(String trayNo);
    List<CellUploadPo> selectCellStateByTrayId(Long trayId);
    List<CellUploadPo> selectCellStateByCells(List<String> list);
}
