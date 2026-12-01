package com.xquant.service;

import com.xquant.common.result.PageResult;
import com.xquant.entity.FileRecord;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    FileRecord upload(MultipartFile file, Long userId, String module);

    PageResult<FileRecord> page(long page, long size);
}
