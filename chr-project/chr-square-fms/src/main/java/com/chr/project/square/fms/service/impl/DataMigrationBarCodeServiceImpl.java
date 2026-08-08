package com.chr.project.square.fms.service.impl;

import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.project.square.fms.entity.DataMigrationBarCode;
import com.chr.project.square.fms.mapper.DataMigrationBarCodeMapper;
import com.chr.project.square.fms.service.DataMigrationBarCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
public class DataMigrationBarCodeServiceImpl implements DataMigrationBarCodeService {
    @Autowired
    private DataMigrationBarCodeMapper dataMigrationBarCodeMapper;
    @Override
    public int save(DataMigrationBarCode dataMigrationBarCode) {
        return dataMigrationBarCodeMapper.insert(dataMigrationBarCode);
    }

    @Override
    public int replaceSave(DataMigrationBarCode record) {
        return dataMigrationBarCodeMapper.replaceInsert(record);
    }

    @Override
    public List<DataMigrationBarCode> queryArchiveCreateByDateTime(Date offlineTime, Integer ... status) {
        if(status==null || status.length==0)
            throw new BussinessException("参数不能为空");
        return dataMigrationBarCodeMapper.queryArchiveCreateByDateTime(offlineTime,Arrays.asList(status));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateArchiveStateBySequence(Integer status, List<Integer> sequence,Integer... state) throws Exception {
        if(sequence==null || sequence.size()==0)
            return Result.ok(false);
        if(state==null || state.length==0)
            throw new BussinessException("参数不能为空");

        int i = dataMigrationBarCodeMapper.updateArchiveStateBySequence(status,sequence, Arrays.asList(state));
        if(i<sequence.size())
           throw  new Exception("更新失败");
        return Result.ok(true);
    }
}
