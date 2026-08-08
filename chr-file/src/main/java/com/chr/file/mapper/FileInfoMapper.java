package com.chr.file.mapper;

import com.chr.base.BaseMapper;
import com.chr.file.model.FileInfo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface FileInfoMapper extends BaseMapper<FileInfo> {
    int batchInsert(List<FileInfo> list);
    FileInfo selectByFileName(String fileName);
}