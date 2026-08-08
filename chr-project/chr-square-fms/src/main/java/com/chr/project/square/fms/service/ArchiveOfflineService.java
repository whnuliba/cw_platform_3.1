package com.chr.project.square.fms.service;

import com.chr.common.result.Result;
import com.chr.project.square.fms.pojo.ArchivePojo;

import java.util.List;

public interface ArchiveOfflineService {
    Result<ArchivePojo> queryArchive(List<String> cellBarCodes);
    Result deleteOriginalData(List<String> cellBarCodes);
}
