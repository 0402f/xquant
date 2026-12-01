package com.xquant.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xquant.common.exception.BizException;
import com.xquant.common.result.PageResult;
import com.xquant.config.OssProperties;
import com.xquant.entity.FileRecord;
import com.xquant.mapper.FileRecordMapper;
import com.xquant.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp", "svg");

    private final FileRecordMapper fileRecordMapper;
    private final OssProperties ossProperties;
    private final ObjectProvider<OSS> ossClientProvider;

    @Override
    public FileRecord upload(MultipartFile file, Long userId) {
        OSS oss = ossClientProvider.getIfAvailable();
        if (oss == null) {
            throw new BizException(500, "对象存储未配置，请设置 ALIYUN_OSS_AK / ALIYUN_OSS_SK 环境变量");
        }
        String originalName = StringUtils.hasText(file.getOriginalFilename())
                ? file.getOriginalFilename() : "file";
        String ext = StringUtils.getFilenameExtension(originalName);
        if (ext == null || !ALLOWED_EXT.contains(ext.toLowerCase())) {
            throw new BizException(400, "仅支持图片格式：jpg/jpeg/png/gif/webp/svg");
        }
        String objectKey = "xquant/" + DateUtil.format(new Date(), "yyyy/MM")
                + "/" + IdUtil.fastSimpleUUID() + "." + ext.toLowerCase();

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(file.getContentType());
        metadata.setContentLength(file.getSize());
        try (InputStream in = file.getInputStream()) {
            oss.putObject(ossProperties.getBucketName(), objectKey, in, metadata);
        } catch (IOException e) {
            throw new BizException(500, "文件读取失败");
        } catch (RuntimeException e) {
            throw new BizException(500, "文件上传失败，请稍后重试");
        }

        FileRecord record = new FileRecord();
        record.setUserId(userId);
        record.setOriginalName(originalName);
        record.setStoredName(objectKey);
        record.setUrl(buildUrl(objectKey));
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

    private String buildUrl(String objectKey) {
        String domain = ossProperties.getDomain();
        if (StringUtils.hasText(domain)) {
            return domain.endsWith("/") ? domain + objectKey : domain + "/" + objectKey;
        }
        return "https://" + ossProperties.getBucketName() + "."
                + ossProperties.getEndpoint() + "/" + objectKey;
    }
}
