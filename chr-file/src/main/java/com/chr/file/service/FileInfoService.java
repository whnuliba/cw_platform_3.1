package com.chr.file.service;

import com.chr.base.BaseService;
import com.chr.common.result.Result;
import com.chr.file.model.FileInfo;

import java.util.List;

/**
 * FileInfoService
 * 2022/10/27 17:40
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public interface FileInfoService extends BaseService<FileInfo> {
    Result batchInsert(List<FileInfo> list);
    FileInfo getFileInfo(String id);
}
