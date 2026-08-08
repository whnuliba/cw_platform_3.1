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
import com.chr.project.square.task.service.ArchiveService;
import com.chr.schedule.TaskJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class OfflineCellArchiveJob extends TaskJob {
    private static final String PROCESS_CODE="00000";
    @Autowired
    private DataMigrationBarCodeService dataMigrationBarCodeService;
    @Autowired
    private ArchiveOfflineService archiveOfflineService;
    @Autowired
    private RedisClientService redisClientService;
    @Autowired
    private ArchiveService archiveService;
    @Autowired
    private CellUploadService cellUploadService;

    private static final String CACHE_DATE_TIME_CODE =  Constant.SYS_PARAMS_PREFIX+"ARCHIVE_CELL_TO_HIS_DATE";
    @Override
    protected void execute(Object scheduleType, Object scheduleCode) {
        Long start = System.currentTimeMillis();
        LogUtils.getInstance(this.getClass()).info("====================归档开始====================");
        int day = 10;
       Object redisObj = redisClientService.get(CACHE_DATE_TIME_CODE);
       if(redisObj!=null)
           day = Integer.parseInt(redisObj.toString());
       //获取当前时间
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.DAY_OF_MONTH,-day);
        List<Integer> status = new ArrayList<>();
       List<DataMigrationBarCode> dataMigrationBarCodeList =  dataMigrationBarCodeService.queryArchiveCreateByDateTime(calendar.getTime(),
               MyConstant.DataMigrationState.ARCHIVE_CREATE.getValue(),
               MyConstant.DataMigrationState.ARCHIVE_RUNNING.getValue());
       if(dataMigrationBarCodeList==null || dataMigrationBarCodeList.size()==0)
           return;
       //List<Integer> seqs = dataMigrationBarCodeList.stream().map(c->c.getSequence()).collect(Collectors.toList());
        try {
            List<String> myCellBarCodes = dataMigrationBarCodeList.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
            List<CellUploadView> cellUploadViews = cellUploadService.selectByCellList(myCellBarCodes);
            //查看当前电芯是否全部结束
            Integer lineState = Constant.LineStates.PKG_SUBMIT.getValue();
            cellUploadViews = cellUploadViews.stream().filter(c->PROCESS_CODE.equals(c.getProcessCode())&&lineState.equals(c.getLineState())).collect(Collectors.toList());

            List<String> cellBarCodes = cellUploadViews.stream().map(c->c.getCellBarCode()).collect(Collectors.toList());
            //过滤出当前不能归档的电信，变更电信标识
            List<Integer> cannotArchives = dataMigrationBarCodeList.stream().filter(c->!cellBarCodes.contains(c.getCellBarCode())).map(c->c.getSequence()).collect(Collectors.toList());
            //更新不能满足变更要求的电芯
            if(cannotArchives.size()>0){
                Result result =dataMigrationBarCodeService.updateArchiveStateBySequence(MyConstant.DataMigrationState.ARCHIVE_PROCESS_COVER.getValue(),cannotArchives,
                        MyConstant.DataMigrationState.ARCHIVE_CREATE.getValue(),
                        MyConstant.DataMigrationState.ARCHIVE_RUNNING.getValue());
            }
            final List<String> filterBarCode = cellBarCodes;
            List<Integer> seqs = dataMigrationBarCodeList.stream().filter(c->filterBarCode.contains(c.getCellBarCode())).map(c->c.getSequence()).collect(Collectors.toList());
            Result result =dataMigrationBarCodeService.updateArchiveStateBySequence(MyConstant.DataMigrationState.ARCHIVE_RUNNING.getValue(),seqs,
                    MyConstant.DataMigrationState.ARCHIVE_CREATE.getValue(),
                    MyConstant.DataMigrationState.ARCHIVE_RUNNING.getValue());
            if(!result.isSuccess())
                return;
            try{
                Result<ArchivePojo> result1 =  archiveOfflineService.queryArchive(cellBarCodes);
                if(!result1.isSuccess())
                    return;
                ArchivePojo archivePojo = result1.getData();
                archivePojo.setCellUploadViews(cellUploadViews);
                Result res = archiveService.archiveInvoke(archivePojo);
                if(res.isSuccess())
                   dataMigrationBarCodeService.updateArchiveStateBySequence(MyConstant.DataMigrationState.ARCHIVE_COMPLETE.getValue(),seqs,MyConstant.DataMigrationState.ARCHIVE_RUNNING.getValue());
            }catch (Exception ex){
                LogUtils.getInstance(this.getClass()).error("更新失败:{}",ex);
            }
        } catch (Exception e) {
            LogUtils.getInstance(this.getClass()).error("更新失败:{}",e);
            return;
        }finally {
            Long end = System.currentTimeMillis();
            LogUtils.getInstance(this.getClass()).info("====================归档结束 耗时"+(end-start)+"====================");
        }

    }
}
