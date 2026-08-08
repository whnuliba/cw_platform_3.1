package com.chr.schedule.mapper;

import com.chr.base.BaseMapper;
import com.chr.schedule.entity.ReportBizTypeDto;
import com.chr.schedule.entity.ReportMeta;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface ReportMetaMapper  extends BaseMapper<ReportMeta> {
    int updateByPrimaryKeyWithBLOBs(ReportMeta record);
    int updateScript(String scripts,String dsText,String id);
    List<ReportMeta> queryByAll();
    List<ReportBizTypeDto> queryBizTypes();
    List<ReportMeta> queryByBizType(String bizType);
    List<ReportMeta> queryByBizTypeAndCode(String bizType,String bizCode);
}
