package com.chr.project.square.fms.mapper;

import com.chr.base.BaseLongMapper;
import com.chr.base.BaseMapper;
import com.chr.project.square.fms.dto.PltInfoDto;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.pojo.UpdatePltBindPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Mapper
@Repository
public interface PltInfoMapper extends BaseLongMapper<PltInfo> {
    PltInfo selectByTrayId(Long trayId);
    PltInfo selectByTrayNo(String trayNo);
    int updateStatusByTrayNo(@Param("status1") int status1, @Param("status") int status, @Param("trayNo") String trayNo);
    PltInfoDto selectPltInfoByToolNo(String trayNo);
    int updatePltByTrayNo(UpdatePltBindPo updatePltBindPo);
    int updateTrayProcessCode(String processId, Date lastModifyTime,String lastModifyUser,String trayNo,String origin_processId);
}
