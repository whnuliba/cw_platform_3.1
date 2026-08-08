package com.chr.schedule.mapper;

import com.chr.base.BaseMapper;
import com.chr.schedule.entity.DataSourceConf;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface DataSourceConfMapper  extends BaseMapper<DataSourceConf> {
    int updateByPrimaryKeyWithBLOBs(DataSourceConf record);
    int updateScript(String scripts,String id);
    List<DataSourceConf> selectByDsCode(String dsCode);
}
