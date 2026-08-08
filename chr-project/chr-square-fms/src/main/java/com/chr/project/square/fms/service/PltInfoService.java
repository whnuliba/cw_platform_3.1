package com.chr.project.square.fms.service;

import com.chr.base.BaseLongService;
import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.project.square.fms.dto.HandleBindCellDto;
import com.chr.project.square.fms.dto.PltInfoDto;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.OrderInfo;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.entity.PltInfoView;
import com.chr.project.square.fms.pojo.UpdatePltBindPo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * ClassName PltInfoService
 * Description
 * Create by 王浩
 * Date 2021/7/1 9:43
 */
public interface PltInfoService  extends BaseLongService<PltInfo> {
    PltInfo selectByTrayId(Long trayId);
    Page<PltInfoView> getPlts(Page<PltInfoView> data);
    PltInfo selectByTrayNo(String trayNo);
    int updateStatusByTrayNo(int status1,int status, String trayNo);
    PltInfoDto selectPltInfoByToolNo(String trayNo);
    Result handleBindCell(HandleBindCellDto handleBindCellDto);
    int breakUp(Long id);
    int insert(PltInfo plt);
    int updatePltByTrayNo(UpdatePltBindPo updatePltBindPo);

    /**
     *
     * @param processId
     * @param lastModifyTime
     * @param lastModifyUser
     * @param trayNo
     * @param origin_processId
     * @return
     */
    int updateTrayProcessCode(String processId, Date lastModifyTime, String lastModifyUser, String trayNo, String origin_processId);
    PltInfoView selectPltViewByTrayNo(String trayNo);

}
