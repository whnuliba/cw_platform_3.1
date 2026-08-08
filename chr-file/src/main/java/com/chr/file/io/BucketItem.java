package com.chr.file.io;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: BucketItem
 * @Date: Create in 8:18 2024/4/19
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
@Data
public class BucketItem {
    private String fileName;
    private String fullFileName;
    private String folderName;
    private String fullFolderName;
    private LocalDateTime lastModifyDate;
    private String fileType;
    private boolean isFolder;
    private String departName;
    private Long size;
    private String id;
    private String displayName;
    private Map<String, String> userMeta;
    private List<BucketItem> children;
}
