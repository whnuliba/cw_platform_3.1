package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.project.square.fms.entity.PalletContainer;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface PalletContainerMapper  extends BaseLongMapper<PalletContainer> {
    int deleteByPrimaryKey(Long id);

    int insert(PalletContainer record);

    int insertSelective(PalletContainer record);

    PalletContainer selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(PalletContainer record);

    int updateByPrimaryKey(PalletContainer record);
}
