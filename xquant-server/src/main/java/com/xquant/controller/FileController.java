package com.xquant.controller;

import com.xquant.common.context.UserContext;
import com.xquant.common.result.PageResult;
import com.xquant.common.result.R;
import com.xquant.entity.FileRecord;
import com.xquant.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/files/upload")
    public R<FileRecord> upload(@RequestParam("file") MultipartFile file,
                                @RequestParam(defaultValue = "common") String module) {
        return R.ok(fileService.upload(file, UserContext.require().id(), module));
    }

    @GetMapping("/admin/files")
    public R<PageResult<FileRecord>> page(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "12") long size) {
        return R.ok(fileService.page(page, size));
    }
}
