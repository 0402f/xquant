package com.xquant.controller;

import com.xquant.common.exception.BizException;
import com.xquant.common.result.R;
import com.xquant.dto.FriendLinkApplyDTO;
import com.xquant.entity.FileRecord;
import com.xquant.entity.FriendLink;
import com.xquant.service.FileService;
import com.xquant.service.FriendLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendLinkController {

    private final FriendLinkService friendLinkService;
    private final FileService fileService;

    @GetMapping
    public R<List<FriendLink>> list() {
        return R.ok(friendLinkService.listPublic());
    }

    @PostMapping("/apply")
    public R<Void> apply(@Valid @RequestBody FriendLinkApplyDTO dto) {
        friendLinkService.applyLink(dto);
        return R.ok();
    }

    /** 访客申请友链时的图标上传：仅限 friend 模块与图片，限制体积 */
    @PostMapping("/apply/logo")
    public R<FileRecord> uploadLogo(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "请选择图标文件");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BizException(400, "图标不能超过 5MB");
        }
        return R.ok(fileService.upload(file, 0L, "friend"));
    }
}
