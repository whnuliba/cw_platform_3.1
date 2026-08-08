package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.dto.CellAttrOcvDto;
import com.chr.project.square.fms.entity.CellAttribute;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CellAttributeMapper {
    int deleteByPrimaryKey(Long id);

    int insert(CellAttribute record);

    int insertSelective(CellAttribute record);

    CellAttribute selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(CellAttribute record);

    int updateByPrimaryKey(CellAttribute record);

    int batchInsert(List<CellAttribute> list);

    int updateByCellBarCode(CellAttribute record);

    int batchUpdateByCellBarCode(List<CellAttribute> list);
    int updateBatchAttrOcv1(List<CellAttribute> list);
    int updateBatchAttrOcv(String ocv,String ir,List<CellAttrOcvDto> list);
    int updateBatchAttrCap(String voltage,String capacity,List<CellAttrOcvDto> list);

}
