package com.chr.project.square.fms.service;

import com.chr.common.result.Result;
import com.chr.project.square.fms.entity.DataMigrationBarCode;

import java.util.Date;
import java.util.List;

public interface DataMigrationBarCodeService {
    int save(DataMigrationBarCode dataMigrationBarCode);
    int replaceSave(DataMigrationBarCode record);

    List<DataMigrationBarCode> queryArchiveCreateByDateTime(Date offlineTime,Integer ... status);

    Result updateArchiveStateBySequence(Integer status, List<Integer> sequence, Integer ... state) throws Exception;
}
