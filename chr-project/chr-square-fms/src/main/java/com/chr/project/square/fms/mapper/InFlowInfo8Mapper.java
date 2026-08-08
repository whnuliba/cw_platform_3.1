package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.InoutFlowBase;
import com.chr.project.square.fms.pojo.InOutRecordPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface InFlowInfo8Mapper extends BaseMapper<InoutFlowBase> {
    int insertBatch(List<InoutFlowBase> list);
    int updateStatusByCellBarCodes(@Param("trayNo") String trayNo,@Param("processCode") String processCode,@Param("status") Integer status, @Param("list") List<String> list);
    int selectCountByCellBarCodes(List<String> list);
    List<InOutRecordPo> selectInTimeDescByTrayAndCell(@Param("trayNo") String trayNo, @Param("list") List<String> list);
    List<InOutRecordPo> selectInTimeDescByTrayAndActId(@Param("processCode") String processCode,@Param("trayNo") String trayNo, @Param("list") List<Long> list);

    List<InoutFlowBase> queryArchiveByCellBarCodes(List<String> list);
    int deleteArchiveByCellBarCodes(List<String> list);
}
