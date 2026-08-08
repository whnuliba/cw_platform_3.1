package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.InoutFlowBase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface OutFlowInfo5Mapper extends BaseMapper<InoutFlowBase> {
    int insertBatch(List<InoutFlowBase> list);
    int updateStatusByCellBarCodes(@Param("trayNo") String trayNo,@Param("processCode") String processCode,@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);
    List<InoutFlowBase> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
}