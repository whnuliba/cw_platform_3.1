package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.project.square.fms.entity.PltOfflineLine;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface PltOfflineLineMapper  extends BaseLongMapper<PltOfflineLine> {

}
