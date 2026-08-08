package com.cw.workflow.mapper;

import com.chr.base.BaseMapper;
import com.cw.workflow.model.CwSeqNoGenerator;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface CwSeqNoGeneratorMapper extends BaseMapper<CwSeqNoGenerator> {
    int updateByClzAndPrefix(String classification, String prefix);
    CwSeqNoGenerator selectByClzAndPrefix(String classification, String prefix);
    int updateIncrease(String id);
}
