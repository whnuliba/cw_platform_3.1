package com.chr.project.square.fms.mapper;

import com.chr.base.BaseMapper;
import com.chr.project.square.fms.entity.BomInfo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface BomInfoMapper  extends BaseMapper<BomInfo> {
    BomInfo selectByBomName(String bomName,String bomRevision);
}