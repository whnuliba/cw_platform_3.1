package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.project.square.fms.entity.PltOfflineLine;
import com.chr.project.square.fms.entity.PltOnLine;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface PltOnLineMapper  extends BaseLongMapper<PltOnLine> {
}
