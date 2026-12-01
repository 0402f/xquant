package com.xquant.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xquant.common.exception.BizException;
import com.xquant.common.result.PageResult;
import com.xquant.entity.FileRecord;
import com.xquant.mapper.FileRecordMapper;
import com.xquant.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp", "svg");

    private final FileRecordMapper fileRecordMapper;

    @Value("${xquant.upload.dir}")
    private String uploadDir;

    @Override
    public FileRecord upload(MultipartFile file, Long userId) {
        String originalName = StringUtils.hasText(file.getOriginalFilename())
                ? file.getOriginalFilename() : "file";
        String ext = StringUtils.getFilenameExtension(originalName);
        if (ext == null || !ALLOWED_EXT.contains(ext.toLowerCase())) {
            throw new BizException(400, "仅支持图片格式：jpg/jpeg/png/gif/webp/svg");
        }
        String datePath = DateUtil.format(new Date(), "yyyy/MM");
        String storedName = IdUtil.fastSimpleUUID() + "." + ext.toLowerCase();
        Path dir = Paths.get(uploadDir).resolve(datePath);
        try {
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(storedName).toFile());
        } catch (IOException e) {
            throw new BizException(500, "文件保存失败");
        }
        FileRecord record = new FileRecord();
        record.setUserId(userId);
        record.setOriginalName(originalName);
        record.setStoredName(storedName);
        record.setUrl("/uploads/" + datePath + "/" + storedName);
        record.setSize(file.getSize());
        record.setMimeType(file.getContentType());
        fileRecordMapper.insert(record);
        return record;
    }

    @Override
    public PageResult<FileRecord> page(long page, long size) {
        return PageResult.of(fileRecordMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<FileRecord>().orderByDesc(FileRecord::getCreatedAt)));
    }
}
