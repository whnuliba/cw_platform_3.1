package com.chr.file.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.file.FileOperationUtils;
import com.chr.file.model.FileInfo;
import com.chr.file.mapper.FileInfoMapper;
import com.chr.file.service.FileInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * FileInfoServiceImpl
 * 2022/10/27 17:40
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Service
public class FileInfoServiceImpl extends BaseServiceImpl<FileInfoMapper, FileInfo> implements FileInfoService {
    @Autowired
    private FileInfoMapper fileInfoMapper;
    @Override
    protected FileInfoMapper mapper() {
        return fileInfoMapper;
    }

    @Override
    protected FileInfo defaultModel() {
        return new FileInfo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result batchInsert(List<FileInfo> list) {
        int i = fileInfoMapper.batchInsert(list);
        if(i<list.size())
            throw new BussinessException("保存失败");
        return null;
    }

    @Override
    public FileInfo getFileInfo(String id) {
        return fileInfoMapper.selectByPrimaryKey(id);
    }

    @Override
    public int del(String Id) {
        FileInfo fileInfo= fileInfoMapper.selectByPrimaryKey(Id);
        //FileOperationUtils
        return super.del(Id);
    }
}
