package com.chr.project.square.fms.mapper;

import com.chr.common.result.Page;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.PltInfoView;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * PltInfoViewMapper继承基类
 */
@Mapper
@Repository
public interface PltInfoViewMapper {
    List<PltInfoView> getPlts(Page<PltInfoView> data);
    int getPltTotal(Page<PltInfoView> data);
    PltInfoView selectPltViewByTrayNo(String trayNo);
}
