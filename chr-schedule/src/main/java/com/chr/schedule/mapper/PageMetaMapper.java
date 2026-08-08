package com.chr.schedule.mapper;

import com.chr.base.BaseMapper;
import com.chr.schedule.entity.PageMeta;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface PageMetaMapper  extends BaseMapper<PageMeta> {
    int updateByPrimaryKeyWithBLOBs(PageMeta record);
    int updateScript(String scripts,String id);
    List<PageMeta> queryByBizTypeAndCode(String bizType, String pageCode);

    List<PageMeta> queryByBizType(String bizType);

}
