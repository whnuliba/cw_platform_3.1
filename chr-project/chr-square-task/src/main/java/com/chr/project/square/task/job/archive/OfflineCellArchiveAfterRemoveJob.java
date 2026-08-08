package com.chr.project.square.task.job.archive;

import com.chr.cache.RedisClientService;
import com.chr.common.Constant;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import com.chr.project.square.fms.MyConstant;
import com.chr.project.square.fms.entity.CellUploadView;
import com.chr.project.square.fms.entity.DataMigrationBarCode;
import com.chr.project.square.fms.pojo.ArchivePojo;
import com.chr.project.square.fms.service.ArchiveOfflineService;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.DataMigrationBarCodeService;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class OfflineCellArchiveAfterRemoveJob  extends TaskJob {
    private static final String PROCESS_CODE="00000";
    @Autowired
    private DataMigrationBarCodeService dataMigrationBarCodeService;
    @Autowired
    private ArchiveOfflineService archiveOfflineService;
    @Autowired
    private RedisClientService redisClientService;
    @Autowired
    private CellUploadService cellUploadService;
    private static final String CACHE_DATE_TIME_CODE =  Constant.SYS_PARAMS_PREFIX+"ARCHIVE_REMOVE_CELL";

    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {
        Long start = System.currentTimeMillis();
        LogUtils.getInstance(this.getClass()).info("====================归档删除开始====================");
        int day = 10;
        Object redisObj = redisClientService.get(CACHE_DATE_TIME_CODE);
        if(redisObj!=null)
            day = Integer.parseInt(redisObj.toString());
        //获取当前时间
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.DAY_OF_MONTH,-day);
        List<DataMigrationBarCode> dataMigrationBarCodeList =  dataMigrationBarCodeService.queryArchiveCreateByDateTime(calendar.getTime(),
                MyConstant.DataMigrationState.ARCHIVE_COMPLETE.getValue(),
                MyConstant.DataMigrationState.ARCHIVE_CLEAR_RUNNING.getValue());
        if(dataMigrationBarCodeList==null || dataMigrationBarCodeList.size()==0)
            return;
        try {
            List<String> cellBarCodes = dataMigrationBarCodeList.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
            /***
             * 判断当前电芯是否可以归档
             */
            List<CellUploadView> cellUploadViews = cellUploadService.selectByCellList(cellBarCodes);
            //查看当前电芯是否全部结束
            cellUploadViews = cellUploadViews.stream().filter(c->PROCESS_CODE.equals(c.getProcessCode())).collect(Collectors.toList());
            cellBarCodes = cellUploadViews.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
            final List<String> filterBarCode = cellBarCodes;
            List<Integer> seqs = dataMigrationBarCodeList.stream().filter(c->filterBarCode.contains(c.getCellBarCode())).map(c->c.getSequence()).collect(Collectors.toList());
            Result result =dataMigrationBarCodeService.updateArchiveStateBySequence(MyConstant.DataMigrationState.ARCHIVE_CLEAR_RUNNING.getValue(),seqs,MyConstant.DataMigrationState.ARCHIVE_COMPLETE.getValue());
            if(!result.isSuccess())
                return;
            Result<ArchivePojo> result1 =  archiveOfflineService.deleteOriginalData(cellBarCodes);
        } catch (Exception e) {
            LogUtils.getInstance(this.getClass()).error("移除数据失败: {}",e);
            return;
        }finally {
            Long end = System.currentTimeMillis();
            LogUtils.getInstance(this.getClass()).info("====================归档删除结束耗时"+(end-start)+"====================");
        }
    }
}
