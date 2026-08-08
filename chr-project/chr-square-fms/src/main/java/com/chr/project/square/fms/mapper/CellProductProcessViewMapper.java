package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.dto.CellStateParamsDto;
import com.chr.project.square.fms.dto.CellStateResultDto;
import com.chr.project.square.fms.entity.CellProductProcessView;
import com.chr.project.square.fms.entity.ScanCellBarCodeInfo;
import com.chr.project.square.fms.vo.CellProductProcessViewVo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CellProductProcessViewMapper {
  List<CellProductProcessView> selectCellProductProcess(String cellBarCode);
  List<CellProductProcessViewVo> cellValueByProcess(int cellProcess , String trayNo);
  List<CellProductProcessView> selectCellProcessByCode(String cellBarCode);
  List<CellStateResultDto> queryCellStateCountByProcess(CellStateParamsDto params);
  List<ScanCellBarCodeInfo> selectScanCellBarCode(String cellBarCode);
}